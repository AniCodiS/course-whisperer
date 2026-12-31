package com.freeuni.coursewhisperer.controller;

import com.freeuni.coursewhisperer.data.api.dto.CommentDTO;
import com.freeuni.coursewhisperer.data.mapper.CommentMapper;
import com.freeuni.coursewhisperer.service.CommentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/comment")
public class CommentController {
    private final CommentService commentService;
    private final CommentMapper commentMapper;

    public CommentController(CommentService commentService, CommentMapper commentMapper) {
        this.commentService = commentService;
        this.commentMapper = commentMapper;
    }

    @GetMapping("/{postId}/all")
    public List<CommentDTO> getComments(@PathVariable Long postId) {
        return commentService.getComments(postId).stream().map(commentMapper::modelToDto).toList();
    }

    @PutMapping("/update/{id}")
    public CommentDTO updateComment(Principal principal, @PathVariable Long id, @RequestBody CommentDTO commentDTO) {
        return commentMapper.modelToDto(
                commentService.updateComment(principal.getName(), id, commentDTO.getContent()));
    }

    @DeleteMapping("/remove/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment(Principal principal, @PathVariable Long id) {
        commentService.deleteComment(principal.getName(), id);
    }
}
