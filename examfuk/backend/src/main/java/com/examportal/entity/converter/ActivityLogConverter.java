package com.examportal.entity.converter;

import com.examportal.entity.model.ActivityLog;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.postgresql.util.PGobject;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

@Converter
public class ActivityLogConverter implements AttributeConverter<List<ActivityLog>, PGobject> {

    private static final Logger log = Logger.getLogger(ActivityLogConverter.class.getName());
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public PGobject convertToDatabaseColumn(List<ActivityLog> attribute) {
        if (attribute == null) {
            attribute = new ArrayList<>();
        }
        
        PGobject pgObject = new PGobject();
        pgObject.setType("jsonb");
        
        try {
            pgObject.setValue(objectMapper.writeValueAsString(attribute));
        } catch (SQLException | JsonProcessingException e) {
            log.severe("Error converting activity log to JSONB: " + e.getMessage());
            throw new RuntimeException("Error converting activity log to JSONB", e);
        }
        
        return pgObject;
    }

    @Override
    public List<ActivityLog> convertToEntityAttribute(PGobject dbData) {
        if (dbData == null || dbData.getValue() == null) {
            return new ArrayList<>();
        }
        
        try {
            return objectMapper.readValue(dbData.getValue(), new TypeReference<List<ActivityLog>>() {});
        } catch (JsonProcessingException e) {
            log.severe("Error converting JSONB to activity log: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
