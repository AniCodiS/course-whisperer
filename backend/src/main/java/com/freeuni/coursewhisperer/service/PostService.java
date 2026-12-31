package com.freeuni.coursewhisperer.service;

import com.freeuni.coursewhisperer.data.entity.PostEntity;
import com.freeuni.coursewhisperer.data.entity.PostVoteEntity;
import com.freeuni.coursewhisperer.data.enums.EPostType;
import com.freeuni.coursewhisperer.data.enums.EPostVote;
import com.freeuni.coursewhisperer.data.mapper.PostMapper;
import com.freeuni.coursewhisperer.data.model.Comment;
import com.freeuni.coursewhisperer.data.model.Post;
import com.freeuni.coursewhisperer.exception.ExceptionFactory;
import com.freeuni.coursewhisperer.repository.PostRepository;
import com.freeuni.coursewhisperer.repository.PostVoteRepository;
import com.freeuni.coursewhisperer.repository.UserScoreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final PostVoteRepository postVoteRepository;
    private final UserScoreRepository userScoreRepository;
    private final CommentService commentService;
    private final PostMapper postMapper;

    public PostService(PostRepository postRepository,
                       PostVoteRepository postVoteRepository,
                       UserScoreRepository userScoreRepository,
                       CommentService commentService,
                       PostMapper postMapper) {
        this.postRepository = postRepository;
        this.postVoteRepository = postVoteRepository;
        this.userScoreRepository = userScoreRepository;
        this.commentService = commentService;
        this.postMapper = postMapper;
    }

    public List<Post> getPosts() {
        return postRepository.getPosts().stream().map(postMapper::entityToModel).toList();
    }

    public List<Post> searchPosts(String username, String subject, EPostType type) {
        return postRepository.searchPosts(username, subject, type).stream().map(postMapper::entityToModel).toList();
    }

    public Post createPost(String username, Post post) {
        PostEntity entity = PostEntity.builder()
                .username(username)
                .subject(post.getSubject())
                .content(post.getContent())
                .type(post.getType())
                .build();
        return postMapper.entityToModel(postRepository.save(entity));
    }

    @Transactional
    public Post updateContent(String username, Long id, String content) {
        if (!StringUtils.hasText(content)) {
            throw ExceptionFactory.postIsEmpty();
        }
        PostEntity post = findOwnPost(username, id);
        post.setContent(content);
        return postMapper.entityToModel(post);
    }

    /**
     * Voting twice in the same way takes the vote back. Voting the other way replaces the old vote.
     * The counters, the vote and the author's score change together or not at all.
     */
    @Transactional
    public Post vote(String username, Long id, EPostVote vote) {
        PostEntity post = lockPost(id);
        PostVoteEntity oldVote = postVoteRepository.findByPostIdAndUsername(id, username);
        int scoreChange = 0;

        if (oldVote != null) {
            scoreChange -= count(post, oldVote.getVote(), -1);
        }
        if (oldVote != null && oldVote.getVote() == vote) {
            postVoteRepository.delete(oldVote);
        } else {
            scoreChange += count(post, vote, 1);
            if (oldVote == null) {
                postVoteRepository.save(new PostVoteEntity(id, username, vote));
            } else {
                oldVote.setVote(vote);
            }
        }
        userScoreRepository.addToScore(post.getUsername(), scoreChange);
        return postMapper.entityToModel(post);
    }

    @Transactional
    public void deletePost(String username, Long id) {
        PostEntity post = findOwnPost(username, id);
        commentService.deleteAllOfPost(id);
        postRepository.delete(post);
    }

    @Transactional
    public Comment addComment(Long id, String username, String comment) {
        // The lock stops the post from being deleted while the comment is saved
        lockPost(id);
        return commentService.createComment(Comment.builder()
                .post(id)
                .username(username)
                .content(comment)
                .build());
    }

    /** Changes the counter of this kind of vote and returns how many points one such vote is worth. */
    private static int count(PostEntity post, EPostVote vote, int change) {
        if (vote == EPostVote.UPVOTE) {
            post.setUpVote(post.getUpVote() + change);
            return 1;
        }
        post.setDownVote(post.getDownVote() + change);
        return -1;
    }

    private PostEntity lockPost(Long id) {
        return postRepository.findByIdForUpdate(id).orElseThrow(ExceptionFactory::postNotFound);
    }

    private PostEntity findOwnPost(String username, Long id) {
        PostEntity post = lockPost(id);
        if (!post.getUsername().equals(username)) {
            throw ExceptionFactory.resourceIsNotYours();
        }
        return post;
    }
}
