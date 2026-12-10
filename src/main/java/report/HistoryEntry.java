package report;

import java.time.LocalDateTime;

/**
 *
 * @param data
 * @param tip
 * @param idAlt
 * @param status
 */
public record HistoryEntry(LocalDateTime data, String tip, Long idAlt, String status) { }
