package documents.core.util.mapping;

import documents.core.data.dto.request.DocumentDraftRequest;
import documents.core.data.dto.response.DocumentResponse;
import documents.core.data.entity.data.Document;
import documents.core.data.enums.DocumentStatuses;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class DocumentMapper {

    private final DocumentEventMapper documentEventMapper;

    public DocumentMapper(DocumentEventMapper documentEventMapper) {
        this.documentEventMapper = documentEventMapper;
    }

    public DocumentResponse toResponse(Document document){
        return new DocumentResponse(
                document.getId(),
                document.getStatus(),
                document.getUpdated(),
                document.getAuthor(),
                document.getName(),
                Optional.ofNullable(document.getDocumentEvents()).map(documentEventMapper::toResponseList).orElse(Collections.emptyList())
        );
    }

    public List<DocumentResponse> toResponseList(List<Document> documents){
        return documents.stream().map(this::toResponse).toList();
    }

    public Document draftRequestToDocument(DocumentDraftRequest draftRequest){
        Document document = new Document();
        document.setExternalId(UUID.randomUUID());
        document.setStatus(DocumentStatuses.DRAFT);
        document.setAuthor(draftRequest.author());
        document.setName(draftRequest.name());
        return document;
    }

}
