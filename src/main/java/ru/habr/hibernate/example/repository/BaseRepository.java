package ru.habr.hibernate.example.repository;

import java.util.List;
import java.util.Optional;

import org.hibernate.Session;
import org.hibernate.SessionFactory;

/**
 * Выполняет базовые операции с сущностями в текущей сессии Hibernate.
 * 
 *
 * @param <T> тип сущности
 * @param <ID> тип её идентификатора
 */
public class BaseRepository<T, ID> {

    protected final SessionFactory sessionFactory;
    private final Class<T> entityClass;

    protected BaseRepository(SessionFactory sessionFactory, Class<T> entityClass) {
        this.sessionFactory = sessionFactory;
        this.entityClass = entityClass;
    }

    protected Session getSession() {
        return sessionFactory.getCurrentSession();
    }


    /**
     * Передаёт новую сущность Hibernate через {@code persist}.
     *
     * @param entity новая сущность
     * @return переданный экземпляр сущности
     */
    public T save(T entity) {
        getSession().persist(entity);
        return entity;
    }
    /**
     * Переносит состояние сущности в текущую сессию через {@code merge}.
     *
     * @param entity сущность с актуальным состоянием
     * @return экземпляр сущности, управляемый текущей сессией
     */
    public T update(T entity) {
        return getSession().merge(entity);
    }
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(getSession().find(entityClass, id));
    }
    public List<T> findAll() {
        return getSession().createQuery("FROM " + entityClass.getSimpleName(), entityClass)
        .getResultList();
    }
    /**
     * Помечает сущность для удаления. Для отсоединённой сущности сначала получает
     * управляемый экземпляр через {@code merge}.
     *
     * @param entity сущность для удаления
     */
    public void delete(T entity) {
        Session session = getSession();
        session.remove(session.contains(entity) ? entity : session.merge(entity));
    }

}
