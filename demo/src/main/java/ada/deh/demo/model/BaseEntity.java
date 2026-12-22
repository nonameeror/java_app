package ada.deh.demo.model;
2
import java.time.LocalDateTime;
import java.util.UUID;

public abstract class BaseEntity {
    private String id;
    private String createdAt;
    private String updatedAt;

    public BaseEntity() {
        this.id = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String now = LocalDateTime.now().toString();
        this.createdAt = now;
        this.updatedAt = now;
    }

    public void touchUpdatedAt() {
        this.updatedAt = LocalDateTime.now().toString();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}
