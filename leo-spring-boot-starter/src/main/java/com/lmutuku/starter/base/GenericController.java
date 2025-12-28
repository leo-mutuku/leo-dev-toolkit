package com.lmutuku.starter.base;

import com.lmutuku.starter.response.ApiResponse;
import com.lmutuku.starter.response.PageResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Generic REST controller providing CRUD endpoints for all entities.
 * Uses Template Method pattern - subclasses override abstract methods to customize behavior.
 *
 * @param <D> DTO type extending BaseDTO
 * @param <ID> ID type (typically Long)
 */
public abstract class GenericController<D extends BaseDTO, ID> {

    /**
     * Get the service for this controller
     */
    protected abstract GenericService<?, D, ID> getService();

    /**
     * Get the resource name for success messages
     */
    protected abstract String getResourceName();

    /**
     * Create a new resource
     * POST /
     */
    @PostMapping
    public ResponseEntity<ApiResponse<D>> create(@Valid @RequestBody D dto) {
        D created = getService().create(dto);
        String message = getResourceName() + " created successfully";
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(message, created));
    }

    /**
     * Update an existing resource
     * PUT /{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<D>> update(
            @PathVariable ID id,
            @Valid @RequestBody D dto) {
        D updated = getService().update(id, dto);
        String message = getResourceName() + " updated successfully";
        return ResponseEntity.ok(ApiResponse.success(message, updated));
    }

    /**
     * Get a resource by ID
     * GET /{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<D>> findById(@PathVariable ID id) {
        D dto = getService().findById(id);
        return ResponseEntity.ok(ApiResponse.success(dto));
    }

    /**
     * Get all resources (paginated)
     * GET /?page=0&size=20&sort=id,desc
     */
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<D>>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        // Limit max page size to prevent abuse
        size = Math.min(size, 100);

        Sort.Direction sortDirection = direction.equalsIgnoreCase("desc")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        Page<D> result = getService().findAll(pageable);
        PageResponse<D> pageResponse = PageResponse.from(result);

        return ResponseEntity.ok(ApiResponse.success(pageResponse));
    }

    /**
     * Delete a resource by ID
     * DELETE /{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable ID id) {
        getService().delete(id);
        String message = getResourceName() + " deleted successfully";
        return ResponseEntity.ok(ApiResponse.success(message, null));
    }

    /**
     * Check if a resource exists
     * HEAD /{id}
     */
    @RequestMapping(value = "/{id}", method = RequestMethod.HEAD)
    public ResponseEntity<Void> exists(@PathVariable ID id) {
        boolean exists = getService().exists(id);
        return exists
                ? ResponseEntity.ok().build()
                : ResponseEntity.notFound().build();
    }

    /**
     * Get count of all resources
     * GET /count
     */
    @GetMapping("/count")
    public ResponseEntity<ApiResponse<Long>> count() {
        long count = getService().count();
        return ResponseEntity.ok(ApiResponse.success(count));
    }
}
