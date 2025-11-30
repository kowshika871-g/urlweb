package com.examportal.service;

import com.examportal.dto.question.QuestionSummaryDTO;
import com.examportal.entity.Question;
import com.examportal.entity.User;
import com.examportal.entity.enums.Difficulty;
import com.examportal.entity.enums.QuestionType;
import com.examportal.repository.QuestionRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class QuestionSearchService {

    private final QuestionRepository questionRepository;

    @Transactional(readOnly = true)
    public Page<QuestionSummaryDTO> searchWithSpecification(SearchCriteria criteria, Pageable pageable) {
        Specification<Question> spec = createSpecification(criteria);
        return questionRepository.findAll(spec, pageable)
                .map(this::convertToSummaryDTO);
    }

    private Specification<Question> createSpecification(SearchCriteria criteria) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Search term - search in content, topic, and tags
            if (criteria.getSearchTerm() != null && !criteria.getSearchTerm().trim().isEmpty()) {
                String searchPattern = "%" + criteria.getSearchTerm().toLowerCase() + "%";
                
                Predicate contentPredicate = criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("content")), searchPattern);
                Predicate topicPredicate = criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("topic")), searchPattern);
                
                // For tags array search (PostgreSQL specific)
                Predicate tagsPredicate = criteriaBuilder.isTrue(
                    criteriaBuilder.function("array_to_string", Boolean.class,
                        root.get("tags"), criteriaBuilder.literal(" "))
                    .in(searchPattern));

                predicates.add(criteriaBuilder.or(contentPredicate, topicPredicate, tagsPredicate));
            }

            // Question type filter
            if (criteria.getType() != null) {
                predicates.add(criteriaBuilder.equal(root.get("type"), criteria.getType()));
            }

            // Topic filter
            if (criteria.getTopic() != null && !criteria.getTopic().trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("topic")), 
                    "%" + criteria.getTopic().toLowerCase() + "%"));
            }

            // Difficulty filter
            if (criteria.getDifficulty() != null) {
                predicates.add(criteriaBuilder.equal(root.get("difficulty"), criteria.getDifficulty()));
            }

            // Created by filter
            if (criteria.getCreatedBy() != null) {
                predicates.add(criteriaBuilder.equal(root.get("createdBy").get("id"), criteria.getCreatedBy()));
            }

            // Tags filter
            if (criteria.getTags() != null && !criteria.getTags().isEmpty()) {
                for (String tag : criteria.getTags()) {
                    // PostgreSQL array contains check
                    Predicate tagPredicate = criteriaBuilder.isTrue(
                        criteriaBuilder.function("array_position", Boolean.class,
                            root.get("tags"), criteriaBuilder.literal(tag))
                        .isNotNull());
                    predicates.add(tagPredicate);
                }
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private QuestionSummaryDTO convertToSummaryDTO(Question question) {
        String contentPreview = question.getContent().length() > 200 
            ? question.getContent().substring(0, 200) + "..." 
            : question.getContent();

        return QuestionSummaryDTO.builder()
                .id(question.getId())
                .type(question.getType())
                .topic(question.getTopic())
                .difficulty(question.getDifficulty())
                .tags(question.getTags() != null ? Arrays.asList(question.getTags()) : List.of())
                .contentPreview(contentPreview)
                .createdByName(question.getCreatedBy().getFullName())
                .createdAt(question.getCreatedAt())
                .updatedAt(question.getUpdatedAt())
                .build();
    }

    public static class SearchCriteria {
        private String searchTerm;
        private QuestionType type;
        private String topic;
        private Difficulty difficulty;
        private UUID createdBy;
        private List<String> tags;

        // Constructors
        public SearchCriteria() {}

        public SearchCriteria(String searchTerm) {
            this.searchTerm = searchTerm;
        }

        // Builder pattern
        public static SearchCriteria builder() {
            return new SearchCriteria();
        }

        public SearchCriteria searchTerm(String searchTerm) {
            this.searchTerm = searchTerm;
            return this;
        }

        public SearchCriteria type(QuestionType type) {
            this.type = type;
            return this;
        }

        public SearchCriteria topic(String topic) {
            this.topic = topic;
            return this;
        }

        public SearchCriteria difficulty(Difficulty difficulty) {
            this.difficulty = difficulty;
            return this;
        }

        public SearchCriteria createdBy(UUID createdBy) {
            this.createdBy = createdBy;
            return this;
        }

        public SearchCriteria tags(List<String> tags) {
            this.tags = tags;
            return this;
        }

        // Getters
        public String getSearchTerm() { return searchTerm; }
        public QuestionType getType() { return type; }
        public String getTopic() { return topic; }
        public Difficulty getDifficulty() { return difficulty; }
        public UUID getCreatedBy() { return createdBy; }
        public List<String> getTags() { return tags; }
    }
}