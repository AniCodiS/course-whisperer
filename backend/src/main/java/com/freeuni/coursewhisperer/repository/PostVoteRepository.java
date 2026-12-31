package com.freeuni.coursewhisperer.repository;

import com.freeuni.coursewhisperer.data.entity.PostVoteEntity;

public interface PostVoteRepository extends AbstractRepository<PostVoteEntity, Long> {
    PostVoteEntity findByPostIdAndUsername(Long postId, String username);
}
