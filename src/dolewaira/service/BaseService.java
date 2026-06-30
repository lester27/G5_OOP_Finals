package dolewaira.service;

import dolewaira.model.BaseModel;
import java.util.List;

public abstract class BaseService<T extends BaseModel> {
    public abstract List<T> getAll();

    public abstract T findById(String id);

    public abstract boolean deleteById(String id);
}
