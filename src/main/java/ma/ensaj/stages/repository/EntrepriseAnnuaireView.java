package ma.ensaj.stages.repository;

public interface EntrepriseAnnuaireView {

    Long getId();

    String getNomEntreprise();

    String getLogo();

    String getDescription();

    String getAdresse();

    String getSecteur();

    boolean getValidee();

    Long getOffresActives();
}
