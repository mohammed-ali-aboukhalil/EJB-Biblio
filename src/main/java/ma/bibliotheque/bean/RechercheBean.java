package ma.bibliotheque.bean;

import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import ma.bibliotheque.entity.Auteur;
import ma.bibliotheque.entity.Bibliothecaire;
import ma.bibliotheque.entity.Categorie;
import ma.bibliotheque.entity.Emprunt;
import ma.bibliotheque.entity.Etudiant;
import ma.bibliotheque.entity.Livre;
import ma.bibliotheque.service.AuteurService;
import ma.bibliotheque.service.BibliothecaireService;
import ma.bibliotheque.service.CategorieService;
import ma.bibliotheque.service.EmpruntService;
import ma.bibliotheque.service.EtudiantService;
import ma.bibliotheque.service.LivreService;

import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class RechercheBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private AuthBean authBean;

    @Inject
    private LivreService livreService;

    @Inject
    private AuteurService auteurService;

    @Inject
    private CategorieService categorieService;

    @Inject
    private EtudiantService etudiantService;

    @Inject
    private BibliothecaireService bibliothecaireService;

    @Inject
    private EmpruntService empruntService;

    private String terme;
    private String termeRecherche;
    private boolean rechercheActive = false;

    private List<Livre> resultatsLivres = List.of();
    private List<Auteur> resultatsAuteurs = List.of();
    private List<Categorie> resultatsCategories = List.of();
    private List<Etudiant> resultatsEtudiants = List.of();
    private List<Bibliothecaire> resultatsBibliothecaires = List.of();
    private List<Emprunt> resultatsEmprunts = List.of();

    public void rechercher() {
        reinitialiserResultats();

        if (!authBean.isConnecte()) {
            rechercheActive = false;
            return;
        }

        String nettoye = terme == null ? "" : terme.trim();
        terme = nettoye;

        if (nettoye.isEmpty()) {
            termeRecherche = null;
            rechercheActive = false;
            return;
        }

        termeRecherche = nettoye;
        rechercheActive = true;

        String viewId = getViewIdCourante();

        if (authBean.isEtudiant()) {
            executerRechercheEtudiant(nettoye, viewId);
        } else if (authBean.isBibliothecaire()) {
            executerRechercheBibliothecaire(nettoye, viewId);
        }
    }

    public void effacer() {
        terme = "";
        termeRecherche = null;
        rechercheActive = false;
        reinitialiserResultats();
    }

    private void executerRechercheEtudiant(String requete, String viewId) {
        AuthBean.UtilisateurConnecte utilisateur = authBean.getUtilisateur();
        if (utilisateur == null) {
            return;
        }

        if ("/etudiant/catalogue.xhtml".equals(viewId)) {
            resultatsLivres = livreService.rechercher(requete);
        } else if ("/etudiant/mes-emprunts.xhtml".equals(viewId)) {
            resultatsEmprunts = empruntService.rechercherParEtudiant(
                    utilisateur.getId(), requete);
        } else {
            // Dashboard ou profil : recherche globale restreinte aux données accessibles à l'étudiant
            resultatsLivres = livreService.rechercher(requete);
            resultatsEmprunts = empruntService.rechercherParEtudiant(
                    utilisateur.getId(), requete);
        }
    }

    private void executerRechercheBibliothecaire(String requete, String viewId) {
        if ("/bibliothecaire/livres.xhtml".equals(viewId)) {
            resultatsLivres = livreService.rechercher(requete);
        } else if ("/bibliothecaire/auteurs.xhtml".equals(viewId)) {
            resultatsAuteurs = auteurService.rechercher(requete);
        } else if ("/bibliothecaire/categories.xhtml".equals(viewId)) {
            resultatsCategories = categorieService.rechercher(requete);
        } else if ("/bibliothecaire/etudiants.xhtml".equals(viewId)) {
            resultatsEtudiants = etudiantService.rechercher(requete);
        } else if ("/bibliothecaire/bibliothecaires.xhtml".equals(viewId)) {
            resultatsBibliothecaires = bibliothecaireService.rechercher(requete);
        } else if ("/bibliothecaire/emprunts.xhtml".equals(viewId)) {
            resultatsEmprunts = empruntService.rechercherTous(requete);
        } else {
            // Dashboard : recherche globale sur toutes les ressources autorisées au bibliothécaire
            resultatsLivres = livreService.rechercher(requete);
            resultatsAuteurs = auteurService.rechercher(requete);
            resultatsCategories = categorieService.rechercher(requete);
            resultatsEtudiants = etudiantService.rechercher(requete);
            resultatsBibliothecaires = bibliothecaireService.rechercher(requete);
            resultatsEmprunts = empruntService.rechercherTous(requete);
        }
    }

    private void reinitialiserResultats() {
        resultatsLivres = List.of();
        resultatsAuteurs = List.of();
        resultatsCategories = List.of();
        resultatsEtudiants = List.of();
        resultatsBibliothecaires = List.of();
        resultatsEmprunts = List.of();
    }

    private String getViewIdCourante() {
        FacesContext context = FacesContext.getCurrentInstance();
        if (context == null || context.getViewRoot() == null) {
            return "";
        }
        String viewId = context.getViewRoot().getViewId();
        return viewId == null ? "" : viewId;
    }

    public int getNombreTotalResultats() {
        return resultatsLivres.size()
                + resultatsAuteurs.size()
                + resultatsCategories.size()
                + resultatsEtudiants.size()
                + resultatsBibliothecaires.size()
                + resultatsEmprunts.size();
    }

    public boolean isAucunResultat() {
        return rechercheActive && getNombreTotalResultats() == 0;
    }

    public String getContexteRechercheLabel() {
        String viewId = getViewIdCourante();
        return switch (viewId) {
            case "/etudiant/catalogue.xhtml", "/bibliothecaire/livres.xhtml" -> "livres";
            case "/etudiant/mes-emprunts.xhtml" -> "mes emprunts";
            case "/bibliothecaire/auteurs.xhtml" -> "auteurs";
            case "/bibliothecaire/categories.xhtml" -> "catégories";
            case "/bibliothecaire/etudiants.xhtml" -> "étudiants";
            case "/bibliothecaire/bibliothecaires.xhtml" -> "bibliothécaires";
            case "/bibliothecaire/emprunts.xhtml" -> "emprunts";
            default -> "tout l'espace";
        };
    }

    public String getPlaceholder() {
        return "Rechercher...";
    }

    public String getTerme() {
        return terme;
    }

    public void setTerme(String terme) {
        this.terme = terme;
    }

    public String getTermeRecherche() {
        return termeRecherche;
    }

    public boolean isRechercheActive() {
        return rechercheActive;
    }

    public List<Livre> getResultatsLivres() {
        return resultatsLivres;
    }

    public List<Auteur> getResultatsAuteurs() {
        return resultatsAuteurs;
    }

    public List<Categorie> getResultatsCategories() {
        return resultatsCategories;
    }

    public List<Etudiant> getResultatsEtudiants() {
        return resultatsEtudiants;
    }

    public List<Bibliothecaire> getResultatsBibliothecaires() {
        return resultatsBibliothecaires;
    }

    public List<Emprunt> getResultatsEmprunts() {
        return resultatsEmprunts;
    }
}
