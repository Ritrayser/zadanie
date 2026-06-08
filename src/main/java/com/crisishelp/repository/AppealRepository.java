package com.crisishelp.repository;

import com.crisishelp.model.Appeal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class AppealRepository {
    private final Map<Long, Appeal> storage = new ConcurrentHashMap<>();
    
    public Appeal save(Appeal appeal) {
        storage.put(appeal.getId(), appeal);
        return appeal;
    }
    
    public Optional<Appeal> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }
    
    public List<Appeal> findAll() {
        return new ArrayList<>(storage.values());
    }
    
    public void deleteById(Long id) {
        storage.remove(id);
    }
    
    public void update(Appeal appeal) {
        storage.put(appeal.getId(), appeal);
    }
}