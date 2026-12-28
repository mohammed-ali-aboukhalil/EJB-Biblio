package ma.bibliotheque.facade;

import jakarta.ejb.Stateless;
import ma.bibliotheque.entity.Bibliothecaire;

import java.util.List;

@Stateless
public class BibliothecaireFacade extends AbstractFacade<Bibliothecaire> {

    public BibliothecaireFacade() {
        super(Bibliothecaire.class);
    }

    public List<Bibliothecaire> rechercher(String terme) {
        if (terme == null || terme.isBlank()) {
            return findAll();
        }
        String motif = preparerMotifLike(terme);
        return em.createQuery(
                "SELECT b FROM Bibliothecaire b "
                        + "WHERE LOWER(b.nom) LIKE :motif ESCAPE '!' "
                        + "OR LOWER(b.email) LIKE :motif ESCAPE '!' "
                        + "OR LOWER(b.matricule) LIKE :motif ESCAPE '!' "
                        + "ORDER BY b.nom",
                Bibliothecaire.class
        ).setParameter("motif", motif)
                .getResultList();
    }
}
