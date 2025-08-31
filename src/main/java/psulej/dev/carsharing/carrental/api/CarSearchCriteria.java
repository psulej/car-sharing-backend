package psulej.dev.carsharing.carrental.api;

public record CarSearchCriteria(String phrase) {

    public static CarSearchCriteria empty() {
        return new CarSearchCriteria(null);
    }
}
