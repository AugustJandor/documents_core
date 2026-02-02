package documents.core.data.entity.data;


import documents.core.data.entity.BaseEntity;
import documents.core.data.enums.EventActions;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(name = "document_events", schema = "data")
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DocumentEvent extends BaseEntity {

    @Column(name = "performed_by")
    private String performedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "action")
    private EventActions action;

    @Column(name = "commentary")
    private String commentary;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "document_id", referencedColumnName = "id")
    private Document document;



}
