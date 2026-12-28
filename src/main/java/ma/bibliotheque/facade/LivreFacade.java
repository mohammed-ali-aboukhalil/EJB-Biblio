package ma.bibliotheque.facade;

import jakarta.ejb.Stateless;
import ma.bibliotheque.entity.Livre;

import java.util.List;

@Stateless
public class LivreFacade extends AbstractFacade<Livre> {

    public LivreFacade() {
        super(Livre.class);
    }

    public List<Livre> trouverTousAvecRelations() {
        return em.createQuery(
                "SELECT l FROM Livre l "
                        + "LEFT JOIN FETCH l.auteur "
                        + "LEFT JOIN FETCH l.categorie",
                Livre.class
        ).getResultList();
    }

    public List<Livre> rechercher(String terme) {
        if (terme == null || terme.isBlank()) {
            return trouverTousAvecRelations();
        }
        String motif = preparerMotifLike(terme);
        return em.createQuery(
                "SELECT DISTINCT l FROM Livre l "
                        + "LEFT JOIN FETCH l.auteur "
                        + "LEFT JOIN FETCH l.categorie "
                        + "WHERE LOWER(l.titre) LIKE :motif ESCAPE '!' "
                        + "OR LOWER(COALESCE(l.isbn, '')) LIKE :motif ESCAPE '!' "
                        + "OR LOWER(COALESCE(l.genre, '')) LIKE :motif ESCAPE '!' "
                        + "OR LOWER(l.auteur.nom) LIKE :motif ESCAPE '!' "
                        + "OR LOWER(l.categorie.libelle) LIKE :motif ESCAPE '!' "
                        + "ORDER BY l.titre",
                Livre.class
        ).setParameter("motif", motif)
                .getResultList();
    }
}
