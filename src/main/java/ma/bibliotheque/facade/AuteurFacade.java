package ma.bibliotheque.facade;

import jakarta.ejb.Stateless;
import ma.bibliotheque.entity.Auteur;

import java.util.List;

@Stateless
public class AuteurFacade extends AbstractFacade<Auteur> {

    public AuteurFacade() {
        super(Auteur.class);
    }

    public List<Auteur> rechercher(String terme) {
        if (terme == null || terme.isBlank()) {
            return findAll();
        }
        String motif = preparerMotifLike(terme);
        return em.createQuery(
                "SELECT a FROM Auteur a "
                        + "WHERE LOWER(a.nom) LIKE :motif ESCAPE '!' "
                        + "OR LOWER(COALESCE(a.nationalite, '')) LIKE :motif ESCAPE '!' "
                        + "ORDER BY a.nom",
                Auteur.class
        ).setParameter("motif", motif)
                .getResultList();
    }
}
