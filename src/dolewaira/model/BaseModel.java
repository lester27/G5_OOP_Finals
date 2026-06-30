package dolewaira.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public abstract class BaseModel implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private LocalDateTime createdAt;

    protected BaseModel(String id) {
        this.id = id;
        this.createdAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public abstract String getSummary();
}
