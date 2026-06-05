package repository;

import java.util.List;
import java.util.Optional;

public interface CrudRepository<T, ID> {

    // Insereaza o entitate noua in baza de date.
    void save(T entity);

    // Cauta o entitate dupa id. Returneaza Optional.empty() daca nu exista.
    Optional<T> findById(ID id);

    // Returneaza toate entitatile din tabel.
    List<T> findAll();

    // Actualizeaza o entitate existenta (identificata prin id-ul ei).
    void update(T entity);

    // Sterge entitatea cu id-ul dat.
    void delete(ID id);
}
