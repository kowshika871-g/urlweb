package com.examportal.entity.enums;

public enum Permission {
    // Question permissions
    CREATE_QUESTIONS,
    EDIT_QUESTIONS,
    DELETE_QUESTIONS,
    VIEW_QUESTIONS,
    
    // Exam permissions
    CREATE_EXAMS,
    EDIT_EXAMS,
    DELETE_EXAMS,
    VIEW_ALL_EXAMS,
    
    // Assignment permissions
    ASSIGN_EXAMS,
    VIEW_ASSIGNMENTS,
    
    // Result permissions
    VIEW_ALL_RESULTS,
    VIEW_OWN_RESULTS,
    
    // Exam taking permissions
    TAKE_EXAMS,
    
    // User management permissions
    MANAGE_USERS,
    CHANGE_ROLES,
    ACTIVATE_DEACTIVATE_USERS,
    
    // System permissions
    VIEW_STATISTICS,
    MANAGE_SYSTEM_SETTINGS
}
