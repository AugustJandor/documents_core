package documents.core.data.repository;

import documents.core.data.entity.data.Document;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DocumentRepository extends JpaRepository<Document, UUID> {

    @Query("SELECT d FROM Document d LEFT JOIN FETCH DocumentEvent de ON de.document = d WHERE d.id IN :ids")
    Page<Document> findByIds(@Param("ids") List<UUID> ids, PageRequest pageRequest);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM Document d WHERE d.id = :id")
    Optional<Document> fetchDocumentForUpdate(@Param("id") UUID id);

    @Query("SELECT d.id FROM Document d WHERE d.status = 'DRAFT'")
    List<UUID> fetchForSubmit(PageRequest pageRequest);

    @Query("SELECT d.id FROM Document d WHERE d.status = 'SUBMITTED'")
    List<UUID> fetchForApprove(PageRequest pageRequest);


}
