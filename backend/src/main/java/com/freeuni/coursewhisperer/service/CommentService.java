package com.freeuni.coursewhisperer.service;

import com.freeuni.coursewhisperer.data.api.dto.CommentDTO;
import com.freeuni.coursewhisperer.data.entity.CommentEntity;
import com.freeuni.coursewhisperer.data.mapper.CommentMapper;
import com.freeuni.coursewhisperer.data.model.Comment;
import com.freeuni.coursewhisperer.exception.ExceptionFactory;
import com.freeuni.coursewhisperer.repository.CommentRepository;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class CommentService extends AbstractService<CommentEntity, Long, Comment, CommentDTO> {
    private final CommentRepository commentRepository;
    private final CommentMapper commentMapper;

    public CommentService(CommentRepository commentRepository,
                          CommentMapper commentMapper) {
        super(commentRepository, commentMapper, CommentEntity.class);
        this.commentRepository = commentRepository;
        this.commentMapper = commentMapper;
    }

    public Comment createComment(Comment comment) {
        if (!StringUtils.hasText(comment.getContent())) {
            throw ExceptionFactory.commentIsEmpty();
        }
        var entity = commentMapper.modelToEntity(comment);
        return commentMapper.entityToModel(commentRepository.save(entity));
    }

    public List<Comment> getComments(Long postId) {
        return commentRepository.getAllByPostId(postId).stream().map(commentMapper::entityToModel).toList();
    }

    public Comment updateComment(String username, Long id, String content) {
        if (!StringUtils.hasText(content)) {
            throw ExceptionFactory.commentIsEmpty();
        }
        var entity = findOwnComment(username, id);
        entity.setContent(content);
        return commentMapper.entityToModel(commentRepository.save(entity));
    }

    public void deleteComment(String username, Long id) {
        commentRepository.delete(findOwnComment(username, id));
    }

    public void deleteAllOfPost(Long postId) {
        commentRepository.deleteByPostId(postId);
    }

    private CommentEntity findOwnComment(String username, Long id) {
        var entity = commentRepository.findById(id).orElseThrow(ExceptionFactory::commentNotFound);
        if (!entity.getUsername().equals(username)) {
            throw ExceptionFactory.commentIsNotYours();
        }
        return entity;
    }
}
