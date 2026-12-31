package com.freeuni.coursewhisperer.controller;

import com.freeuni.coursewhisperer.data.api.dto.CommentDTO;
import com.freeuni.coursewhisperer.data.api.dto.PostDTO;
import com.freeuni.coursewhisperer.data.enums.EPostType;
import com.freeuni.coursewhisperer.data.enums.EPostVote;
import com.freeuni.coursewhisperer.data.mapper.CommentMapper;
import com.freeuni.coursewhisperer.data.mapper.PostMapper;
import com.freeuni.coursewhisperer.service.PostService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/post")
public class PostController {

    private final PostService postService;
    private final PostMapper postMapper;
    private final CommentMapper commentMapper;

    public PostController(PostService postService, PostMapper postMapper, CommentMapper commentMapper) {
        this.postService = postService;
        this.postMapper = postMapper;
        this.commentMapper = commentMapper;
    }

    @PostMapping("/create")
    public PostDTO addPost(Principal principal, @RequestBody @Valid PostDTO postDTO) {
        return postMapper.modelToDto(postService.createPost(principal.getName(), postMapper.dtoToModel(postDTO)));
    }

    @GetMapping("/all")
    public List<PostDTO> getPosts() {
        return postService.getPosts().stream().map(postMapper::modelToDto).toList();
    }

    @GetMapping("/search")
    public List<PostDTO> searchPosts(@RequestParam(required = false) String username,
                                     @RequestParam(required = false) String subject,
                                     @RequestParam(required = false) EPostType type) {
        return postService.searchPosts(username, subject, type).stream().map(postMapper::modelToDto).toList();
    }

    @PutMapping("/update/{id}")
    public PostDTO updateContent(Principal principal, @PathVariable Long id, @RequestParam String content) {
        return postMapper.modelToDto(postService.updateContent(principal.getName(), id, content));
    }

    @PutMapping("/vote/{id}")
    public PostDTO vote(Principal principal, @PathVariable Long id, @RequestParam EPostVote vote) {
        return postMapper.modelToDto(postService.vote(principal.getName(), id, vote));
    }

    @PutMapping("/{postId}")
    public CommentDTO addComment(Principal principal, @PathVariable Long postId, @RequestParam String comment) {
        return commentMapper.modelToDto(postService.addComment(postId, principal.getName(), comment));
    }

    @DeleteMapping("/delete/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePost(Principal principal, @PathVariable Long id) {
        postService.deletePost(principal.getName(), id);
    }
}
