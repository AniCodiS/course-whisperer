package com.freeuni.coursewhisperer.repository;

import com.freeuni.coursewhisperer.data.entity.PersonalInformationEntity;
import org.springframework.stereotype.Repository;

@Repository
public interface PersonalInformationRepository extends AbstractRepository<PersonalInformationEntity, Long> {
    PersonalInformationEntity findByUserUsername(String username);

    void deleteByUserUsername(String username);
}
