package documents.core.controller;

import documents.core.data.dto.response.*;
import documents.core.service.DocumentService;
import documents.core.data.dto.request.ConcurrentApprovalRequest;
import documents.core.data.dto.request.DocumentDraftRequest;
import documents.core.data.dto.request.DocumentSearchFilter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/document")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping("/create")
    public ResponseEntity<DocumentResponse> create(@RequestBody DocumentDraftRequest request) {
        return new ResponseEntity<>(documentService.create(request), HttpStatus.CREATED);
    }

    @GetMapping("/findOne")
    public ResponseEntity<DocumentResponse> findOne(@RequestParam("id") UUID id) {
        return new ResponseEntity<>(documentService.findOne(id), HttpStatus.OK);
    }

    @GetMapping("/findAll")
    public ResponseEntity<List<DocumentResponse>> findAll(@RequestBody List<UUID> ids,
                                                          @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
                                                          @RequestParam(value = "pageSize", required = false, defaultValue = "5") Integer pageSize,
                                                          @RequestParam(value = "sortingProperty", required = false, defaultValue = "id") String sortingProperty,
                                                          @RequestParam(value = "sortingOrder", required = false, defaultValue = "ASC") String sortingOrder) {
        return new ResponseEntity<>(documentService.findAll(ids, page, pageSize, sortingProperty, sortingOrder), HttpStatus.OK);
    }

    @PutMapping("/submit")
    public ResponseEntity<List<DocumentSubmissionResponse>> submit(
            @RequestBody List<UUID> ids,
            @RequestParam("initiator") String initiator,
            @RequestParam(value = "commentary", required = false, defaultValue = "") String commentary) {
        return new ResponseEntity<>(documentService.submit(ids, initiator, commentary), HttpStatus.OK);
    }

    @PutMapping("/approve")
    public ResponseEntity<List<DocumentApprovalResponse>> approve(
            @RequestBody List<UUID> ids,
            @RequestParam("initiator") String initiator,
            @RequestParam(value = "commentary", required = false, defaultValue = "") String commentary) {
        return new ResponseEntity<>(documentService.approve(ids, initiator, commentary), HttpStatus.OK);
    }

    @PostMapping("/search")
    public ResponseEntity<List<DocumentFilteredResponse>> search(@RequestBody DocumentSearchFilter filter,
                                                                 @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
                                                                 @RequestParam(value = "pageSize", required = false, defaultValue = "5") Integer pageSize,
                                                                 @RequestParam(value = "sortingProperty", required = false, defaultValue = "id") String sortingProperty,
                                                                 @RequestParam(value = "sortingOrder", required = false, defaultValue = "ASC") String sortingOrder) {
        return new ResponseEntity<>(documentService.search(filter, page, pageSize, sortingProperty, sortingOrder), HttpStatus.OK);
    }

    @PutMapping("/approveConcurrently")
    public ResponseEntity<ConcurrentApprovalResponse> approveConcurrently(@RequestBody ConcurrentApprovalRequest request) {
        return new ResponseEntity<>(documentService.approveConcurrently(request), HttpStatus.OK);
    }


}
