package ma.bibliotheque.facade;

import jakarta.ejb.Stateless;
import jakarta.persistence.TypedQuery;
import ma.bibliotheque.entity.Emprunt;
import ma.bibliotheque.enums.StatutEmprunt;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Stateless
public class EmpruntFacade extends AbstractFacade<Emprunt> {

    public EmpruntFacade() {
        super(Emprunt.class);
    }

    public List<Emprunt> rechercherTous(String terme) {
        if (terme == null || terme.isBlank()) {
            return em.createQuery(
                    "SELECT e FROM Emprunt e "
                            + "JOIN FETCH e.etudiant "
                            + "JOIN FETCH e.livre "
                            + "ORDER BY e.dateDebut DESC, e.id DESC",
                    Emprunt.class
            ).getResultList();
        }

        String motif = preparerMotifLike(terme);
        List<StatutEmprunt> statuts = detecterStatuts(terme);
        String jpql = "SELECT DISTINCT e FROM Emprunt e "
                + "JOIN FETCH e.etudiant "
                + "JOIN FETCH e.livre "
                + "WHERE LOWER(e.etudiant.nom) LIKE :motif ESCAPE '!' "
                + "OR LOWER(e.livre.titre) LIKE :motif ESCAPE '!'";
        if (!statuts.isEmpty()) {
            jpql += " OR e.statut IN :statuts";
        }
        jpql += " ORDER BY e.dateDebut DESC, e.id DESC";

        TypedQuery<Emprunt> query = em.createQuery(jpql, Emprunt.class)
                .setParameter("motif", motif);
        if (!statuts.isEmpty()) {
            query.setParameter("statuts", statuts);
        }
        return query.getResultList();
    }

    public List<Emprunt> rechercherParEtudiant(Long etudiantId, String terme) {
        if (etudiantId == null) {
            throw new IllegalArgumentException("L'identifiant étudiant est obligatoire.");
        }
        if (terme == null || terme.isBlank()) {
            return em.createQuery(
                    "SELECT e FROM Emprunt e "
                            + "JOIN FETCH e.etudiant "
                            + "JOIN FETCH e.livre "
                            + "WHERE e.etudiant.id = :etudiantId "
                            + "ORDER BY e.dateDebut DESC, e.id DESC",
                    Emprunt.class
            ).setParameter("etudiantId", etudiantId)
                    .getResultList();
        }

        String motif = preparerMotifLike(terme);
        List<StatutEmprunt> statuts = detecterStatuts(terme);
        String jpql = "SELECT DISTINCT e FROM Emprunt e "
                + "JOIN FETCH e.etudiant "
                + "JOIN FETCH e.livre "
                + "WHERE e.etudiant.id = :etudiantId "
                + "AND (LOWER(e.livre.titre) LIKE :motif ESCAPE '!'";
        if (!statuts.isEmpty()) {
            jpql += " OR e.statut IN :statuts";
        }
        jpql += ") ORDER BY e.dateDebut DESC, e.id DESC";

        TypedQuery<Emprunt> query = em.createQuery(jpql, Emprunt.class)
                .setParameter("etudiantId", etudiantId)
                .setParameter("motif", motif);
        if (!statuts.isEmpty()) {
            query.setParameter("statuts", statuts);
        }
        return query.getResultList();
    }

    private List<StatutEmprunt> detecterStatuts(String terme) {
        String normalise = normaliserTexte(terme);
        if (normalise.isEmpty()) {
            return List.of();
        }
        List<StatutEmprunt> correspondances = new ArrayList<>();
        for (StatutEmprunt statut : StatutEmprunt.values()) {
            String libelle = normaliserTexte(statut.name());
            String libelleEspace = libelle.replace('_', ' ');
            if (libelle.contains(normalise) || libelleEspace.contains(normalise)) {
                correspondances.add(statut);
            }
        }
        return correspondances;
    }

    private String normaliserTexte(String valeur) {
        return Normalizer.normalize(valeur, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .trim();
    }
}
