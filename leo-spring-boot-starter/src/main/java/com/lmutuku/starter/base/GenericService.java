package com.lmutuku.starter.base;

import com.lmutuku.starter.exception.ResourceNotFoundException;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Generic service providing CRUD operations for all entities.
 * Uses Template Method pattern - subclasses override abstract methods to customize behavior.
 *
 * @param <T> Entity type extending BaseEntity
 * @param <D> DTO type extending BaseDTO
 * @param <ID> ID type (typically Long)
 */
public abstract class GenericService<T extends BaseEntity, D extends BaseDTO, ID> {

    /**
     * Get the JPA repository for this entity
     */
    protected abstract JpaRepository<T, ID> getRepository();

    /**
     * Get the ModelMapper instance for entity-DTO conversion
     */
    protected abstract ModelMapper getMapper();

    /**
     * Get the entity class
     */
    protected abstract Class<T> getEntityClass();

    /**
     * Get the DTO class
     */
    protected abstract Class<D> getDtoClass();

    /**
     * Get the resource name for error messages
     */
    protected String getResourceName() {
        return getEntityClass().getSimpleName();
    }

    /**
     * Create a new entity
     */
    @Transactional
    public D create(D dto) {
        beforeCreate(dto);
        T entity = getMapper().map(dto, getEntityClass());
        T savedEntity = getRepository().save(entity);
        afterCreate(savedEntity);
        return getMapper().map(savedEntity, getDtoClass());
    }

    /**
     * Update an existing entity
     */
    @Transactional
    public D update(ID id, D dto) {
        T existingEntity = getRepository().findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(getResourceName(), String.valueOf(id)));

        beforeUpdate(id, dto, existingEntity);

        // Map DTO to existing entity (preserves id and audit fields)
        getMapper().map(dto, existingEntity);

        T updatedEntity = getRepository().save(existingEntity);
        afterUpdate(updatedEntity);

        return getMapper().map(updatedEntity, getDtoClass());
    }

    /**
     * Find entity by ID
     */
    @Transactional(readOnly = true)
    public D findById(ID id) {
        T entity = getRepository().findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(getResourceName(), String.valueOf(id)));
        return getMapper().map(entity, getDtoClass());
    }

    /**
     * Find all entities (paginated)
     */
    @Transactional(readOnly = true)
    public Page<D> findAll(Pageable pageable) {
        Page<T> entities = getRepository().findAll(pageable);
        return entities.map(entity -> getMapper().map(entity, getDtoClass()));
    }

    /**
     * Find all entities (non-paginated)
     */
    @Transactional(readOnly = true)
    public List<D> findAll() {
        List<T> entities = getRepository().findAll();
        return entities.stream()
                .map(entity -> getMapper().map(entity, getDtoClass()))
                .collect(Collectors.toList());
    }

    /**
     * Delete entity by ID
     */
    @Transactional
    public void delete(ID id) {
        T entity = getRepository().findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(getResourceName(), String.valueOf(id)));

        beforeDelete(id, entity);
        getRepository().delete(entity);
        afterDelete(id);
    }

    /**
     * Check if entity exists by ID
     */
    @Transactional(readOnly = true)
    public boolean exists(ID id) {
        return getRepository().existsById(id);
    }

    /**
     * Count all entities
     */
    @Transactional(readOnly = true)
    public long count() {
        return getRepository().count();
    }

    // Lifecycle hooks - override in subclasses to add custom behavior

    /**
     * Called before creating an entity. Override to add validation or business logic.
     */
    protected void beforeCreate(D dto) {
        // Override in subclass if needed
    }

    /**
     * Called after creating an entity. Override to add post-creation logic.
     */
    protected void afterCreate(T entity) {
        // Override in subclass if needed
    }

    /**
     * Called before updating an entity. Override to add validation or business logic.
     */
    protected void beforeUpdate(ID id, D dto, T existingEntity) {
        // Override in subclass if needed
    }

    /**
     * Called after updating an entity. Override to add post-update logic.
     */
    protected void afterUpdate(T entity) {
        // Override in subclass if needed
    }

    /**
     * Called before deleting an entity. Override to add validation or business logic.
     */
    protected void beforeDelete(ID id, T entity) {
        // Override in subclass if needed
    }

    /**
     * Called after deleting an entity. Override to add post-deletion logic.
     */
    protected void afterDelete(ID id) {
        // Override in subclass if needed
    }
}
