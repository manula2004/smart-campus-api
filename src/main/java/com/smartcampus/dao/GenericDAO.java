package com.smartcampus.dao;

import com.smartcampus.model.BaseModel;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class GenericDAO<T extends BaseModel> {
    private final Map<String, T> dataMap = new ConcurrentHashMap<>();

    public void save(T entity)              { dataMap.put(entity.getId(), entity); }
    public T findById(String id)            { return dataMap.get(id); }
    public Collection<T> findAll()          { return dataMap.values(); }
    public void delete(String id)           { dataMap.remove(id); }
    public boolean exists(String id)        { return dataMap.containsKey(id); }
}
