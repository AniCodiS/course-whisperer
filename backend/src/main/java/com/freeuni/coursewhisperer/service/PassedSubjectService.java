package com.freeuni.coursewhisperer.service;

import com.freeuni.coursewhisperer.data.entity.PassedSubjectEntity;
import com.freeuni.coursewhisperer.data.entity.SubjectEntity;
import com.freeuni.coursewhisperer.data.enums.EGrade;
import com.freeuni.coursewhisperer.data.mapper.PassedSubjectMapper;
import com.freeuni.coursewhisperer.data.model.PassedSubject;
import com.freeuni.coursewhisperer.exception.ExceptionFactory;
import com.freeuni.coursewhisperer.repository.PassedSubjectRepository;
import com.freeuni.coursewhisperer.repository.SubjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PassedSubjectService {

    private final PassedSubjectRepository passedSubjectRepository;
    private final SubjectRepository subjectRepository;
    private final PassedSubjectMapper mapper;

    public PassedSubjectService(PassedSubjectRepository passedSubjectRepository,
                                SubjectRepository subjectRepository,
                                PassedSubjectMapper mapper) {
        this.passedSubjectRepository = passedSubjectRepository;
        this.subjectRepository = subjectRepository;
        this.mapper = mapper;
    }

    /** Codes of the subjects with a grade better than F. */
    public Set<String> getPassedSubjectCodes(String username) {
        return passedSubjectRepository.findByUsernameAndGradeNot(username, EGrade.F).stream()
                .map(PassedSubjectEntity::getSubject)
                .collect(Collectors.toSet());
    }

    /** All grades of a student, also the failed ones. */
    public List<PassedSubject> getGradedSubjects(String username) {
        var grades = passedSubjectRepository.findByUsernameOrderByGradeScoreAsc(username);
        var names = subjectRepository.findAllById(grades.stream().map(PassedSubjectEntity::getSubject).toList())
                .stream().collect(Collectors.toMap(SubjectEntity::getCode, SubjectEntity::getName));
        return grades.stream().map(grade -> toModel(grade, names.get(grade.getSubject()))).toList();
    }

    @Transactional
    public PassedSubject createPassedSubject(String username, String subjectCode, int score) {
        SubjectEntity subject = subjectRepository.findById(subjectCode).orElseThrow(ExceptionFactory::subjectNotFound);
        if (passedSubjectRepository.existsByUsernameAndSubject(username, subjectCode)) {
            throw ExceptionFactory.resourceAlreadyExist();
        }
        var entity = passedSubjectRepository.save(
                new PassedSubjectEntity(username, subjectCode, EGrade.fromScore(score), score));
        return toModel(entity, subject.getName());
    }

    @Transactional
    public PassedSubject updateGrade(String username, Long id, int score) {
        PassedSubjectEntity entity = findOwn(username, id);
        entity.setGradeScore(score);
        entity.setGrade(EGrade.fromScore(score));
        return toModel(entity, subjectRepository.findById(entity.getSubject()).map(SubjectEntity::getName).orElse(null));
    }

    @Transactional
    public void deletePassedSubject(String username, Long id) {
        passedSubjectRepository.delete(findOwn(username, id));
    }

    private PassedSubjectEntity findOwn(String username, Long id) {
        PassedSubjectEntity entity = passedSubjectRepository.findById(id)
                .orElseThrow(() -> ExceptionFactory.resourceNotFound(PassedSubject.class, id.toString()));
        if (!entity.getUsername().equals(username)) {
            throw ExceptionFactory.resourceIsNotYours();
        }
        return entity;
    }

    private PassedSubject toModel(PassedSubjectEntity entity, String subjectName) {
        PassedSubject model = mapper.entityToModel(entity);
        model.setSubjectName(subjectName);
        return model;
    }
}
