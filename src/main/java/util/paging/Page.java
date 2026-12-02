package util.paging;

import java.util.List;

public class Page<E> {
    private final List<E> elementsOnPage;
    private final long totalNumberOfElements;

    public Page(List<E> elementsOnPage, long totalNumberOfElements) {
        this.elementsOnPage = elementsOnPage;
        this.totalNumberOfElements = totalNumberOfElements;
    }

    public List<E> getElementsOnPage() {
        return elementsOnPage;
    }

    public long getTotalNumberOfElements() {
        return totalNumberOfElements;
    }
}
