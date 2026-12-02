package util.paging;

public class Pageable {
    private final int pageNumber;
    private final int pageSize;

    public Pageable(int pageNumber, int pageSize) {
        if (pageNumber < 0){
            throw new IllegalArgumentException("Numarul paginii nu poate fi negativ!");
        }
        if (pageSize <= 0){
            throw new IllegalArgumentException("Dimensiunea paginii trebuie sa fie pozitiva!");
        }
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
    }

    public int getPageSize() {
        return pageSize;
    }

    public int getPageNumber() {
        return pageNumber;
    }
}
