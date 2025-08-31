package psulej.dev.carsharing.carrental.api;

public record ClientSearchCriteria(String phrase) {

    public static ClientSearchCriteria empty() {
        return new ClientSearchCriteria(null);
    }
}
