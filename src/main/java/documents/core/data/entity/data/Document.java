package documents.core.data.entity.data;


import documents.core.data.entity.BaseEntity;
import documents.core.data.enums.DocumentStatuses;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Table(name = "documents", schema = "data")
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Document extends BaseEntity {

    @Column(name = "external_id", nullable = false)
    private UUID externalId;

    @Column(name = "author")
    private String author;

    @Column(name = "name")
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private DocumentStatuses status;

    @OneToMany(fetch = FetchType.EAGER, mappedBy = "document")
    private List<DocumentEvent> documentEvents;

}
