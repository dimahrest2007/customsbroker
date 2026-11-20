public abstract class CustomsParticipant implements IDocumentPackageHandler {
    protected String id;
    protected String name;
    protected String contactEmail;

    public CustomsParticipant(String id, String name, String contactEmail) {
        this.id = id;
        this.name = name;
        this.contactEmail = contactEmail;
    }

    public String getParticipantInfo() {
        return id + ": " + name + " (" + contactEmail + ")";
    }

    public abstract boolean processDocumentPackage(DocumentPackage pkg);

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getContactEmail() {
        return contactEmail;
    }
}
