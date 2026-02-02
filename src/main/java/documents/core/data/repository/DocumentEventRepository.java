package documents.core.data.repository;


import documents.core.data.entity.data.DocumentEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DocumentEventRepository extends JpaRepository<DocumentEvent, UUID> {
}
