package ma.bibliotheque.facade;

import jakarta.ejb.Stateless;
import ma.bibliotheque.entity.Etudiant;

import java.util.List;

@Stateless
public class EtudiantFacade extends AbstractFacade<Etudiant> {

    public EtudiantFacade() {
        super(Etudiant.class);
    }

    public List<Etudiant> rechercher(String terme) {
        if (terme == null || terme.isBlank()) {
            return findAll();
        }
        String motif = preparerMotifLike(terme);
        Long idExact = extraireId(terme);
        if (idExact != null) {
            return em.createQuery(
                    "SELECT e FROM Etudiant e "
                            + "WHERE e.id = :idExact "
                            + "OR LOWER(e.nom) LIKE :motif ESCAPE '!' "
                            + "OR LOWER(e.email) LIKE :motif ESCAPE '!' "
                            + "OR LOWER(COALESCE(e.tele, '')) LIKE :motif ESCAPE '!' "
                            + "ORDER BY e.nom",
                    Etudiant.class
            ).setParameter("idExact", idExact)
                    .setParameter("motif", motif)
                    .getResultList();
        }
        return em.createQuery(
                "SELECT e FROM Etudiant e "
                        + "WHERE LOWER(e.nom) LIKE :motif ESCAPE '!' "
                        + "OR LOWER(e.email) LIKE :motif ESCAPE '!' "
                        + "OR LOWER(COALESCE(e.tele, '')) LIKE :motif ESCAPE '!' "
                        + "ORDER BY e.nom",
                Etudiant.class
        ).setParameter("motif", motif)
                .getResultList();
    }

    private Long extraireId(String terme) {
        String nettoye = terme.trim();
        if (nettoye.isEmpty()) {
            return null;
        }
        try {
            long valeur = Long.parseLong(nettoye);
            return valeur > 0 ? valeur : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
