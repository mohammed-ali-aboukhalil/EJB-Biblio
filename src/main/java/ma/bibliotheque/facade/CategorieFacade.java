package ma.bibliotheque.facade;

import jakarta.ejb.Stateless;
import ma.bibliotheque.entity.Categorie;

import java.util.List;

@Stateless
public class CategorieFacade extends AbstractFacade<Categorie> {

    public CategorieFacade() {
        super(Categorie.class);
    }

    public List<Categorie> rechercher(String terme) {
        if (terme == null || terme.isBlank()) {
            return findAll();
        }
        String motif = preparerMotifLike(terme);
        return em.createQuery(
                "SELECT c FROM Categorie c "
                        + "WHERE LOWER(c.libelle) LIKE :motif ESCAPE '!' "
                        + "OR LOWER(COALESCE(c.description, '')) LIKE :motif ESCAPE '!' "
                        + "ORDER BY c.libelle",
                Categorie.class
        ).setParameter("motif", motif)
                .getResultList();
    }
}
