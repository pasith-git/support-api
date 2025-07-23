package com.bp.api.models;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.*;

public class MappingNode {
    public String alias;
    public String fieldName;
    public boolean isCollection;
    public String idField;
    public List<String> columns;
    public List<MappingNode> children = new ArrayList<>();

    public MappingNode(String alias, String fieldName, boolean isCollection, String idField, List<String> columns) {
        this.alias = alias;
        this.fieldName = fieldName;
        this.isCollection = isCollection;
        this.idField = idField;
        this.columns = columns;
    }

    public void addChild(MappingNode child) {
        children.add(child);
    }
}
