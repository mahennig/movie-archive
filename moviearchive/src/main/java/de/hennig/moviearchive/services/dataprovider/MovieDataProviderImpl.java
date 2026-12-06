package de.hennig.moviearchive.services.dataprovider;

import com.vaadin.data.provider.AbstractBackEndDataProvider;
import com.vaadin.data.provider.Query;
import com.vaadin.data.provider.QuerySortOrder;
import com.vaadin.shared.data.sort.SortDirection;
import de.hennig.moviearchive.domain.Movie;
import de.hennig.moviearchive.domain.core.FilterAttributes;
import de.hennig.moviearchive.repositories.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Expression;
import javax.persistence.criteria.Order;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * Backend data provider for the movie grid. Filtering, sorting and paging run in the database.
 */
@Service
public class MovieDataProviderImpl extends AbstractBackEndDataProvider<Movie, FilterAttributes> implements MovieDataProvider {

    private static final long serialVersionUID = 1L;

    @Autowired
    private transient MovieRepository movieRepository;

    @PersistenceContext
    private transient EntityManager entityManager;

    @Transactional
    @Override
    public void save(Movie movie) {
        movieRepository.save(movie);
        refreshAll();
    }

    @Transactional
    @Override
    public void delete(Movie movie) {
        if (movie.isPersisted()) {
            movieRepository.deleteById(movie.getId());
        }
        refreshAll();
    }

    @Override
    protected Stream<Movie> fetchFromBackEnd(Query<Movie, FilterAttributes> query) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Movie> cq = cb.createQuery(Movie.class);
        Root<Movie> root = cq.from(Movie.class);
        cq.where(predicates(cb, root, query.getFilter().orElse(null)));
        cq.orderBy(orders(cb, root, query.getSortOrders()));

        return entityManager.createQuery(cq)
                .setFirstResult(query.getOffset())
                .setMaxResults(query.getLimit())
                .getResultList()
                .stream();
    }

    @Override
    protected int sizeInBackEnd(Query<Movie, FilterAttributes> query) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<Movie> root = cq.from(Movie.class);
        cq.select(cb.count(root));
        cq.where(predicates(cb, root, query.getFilter().orElse(null)));
        return entityManager.createQuery(cq).getSingleResult().intValue();
    }

    private static Predicate[] predicates(CriteriaBuilder cb, Root<Movie> root, FilterAttributes filter) {
        List<Predicate> predicates = new ArrayList<>();
        if (filter == null) {
            return new Predicate[0];
        }

        Expression<String> title = cb.lower(root.get("title"));

        if (!filter.isSearchTextEmpty()) {
            String pattern = containsPattern(filter.getSearchText());
            predicates.add(cb.or(
                    cb.like(title, pattern, '\\'),
                    cb.like(cb.lower(root.get("directors")), pattern, '\\'),
                    cb.like(cb.lower(root.get("cast")), pattern, '\\')));
        }

        if (!filter.isCapitalEmpty()) {
            String capital = filter.getCapital().trim();
            if ("#".equals(capital)) {
                List<Predicate> digits = new ArrayList<>();
                for (char c = '0'; c <= '9'; c++) {
                    digits.add(cb.like(title, c + "%"));
                }
                predicates.add(cb.or(digits.toArray(new Predicate[0])));
            } else {
                predicates.add(cb.like(title, escape(capital.toLowerCase(Locale.ROOT)) + "%", '\\'));
            }
        }

        if (!filter.isGenreEmpty()) {
            predicates.add(cb.like(cb.lower(root.get("genres")), containsPattern(filter.getGenre()), '\\'));
        }

        return predicates.toArray(new Predicate[0]);
    }

    private static List<Order> orders(CriteriaBuilder cb, Root<Movie> root, List<QuerySortOrder> sortOrders) {
        List<Order> orders = new ArrayList<>();
        for (QuerySortOrder sortOrder : sortOrders) {
            Expression<?> property = root.get(sortOrder.getSorted());
            orders.add(sortOrder.getDirection() == SortDirection.DESCENDING ? cb.desc(property) : cb.asc(property));
        }
        if (orders.isEmpty()) {
            orders.add(cb.asc(root.get("title")));
        }
        // Stable order for paging.
        orders.add(cb.asc(root.get("id")));
        return orders;
    }

    private static String containsPattern(String text) {
        return "%" + escape(text.trim().toLowerCase(Locale.ROOT)) + "%";
    }

    private static String escape(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
