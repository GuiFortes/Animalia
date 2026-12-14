package service;

import dao.ObservationDAO;
import dao.AnimalDAO;

import model.HistoryFilter;
import model.ObservationHistoryEntry;
import model.PageResult;

import model.enums.HistorySort;

import java.sql.SQLException;

public class HistoryService {

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    private final ObservationDAO observationDAO =
            new ObservationDAO();

    private final AnimalDAO animalDAO =
            new AnimalDAO();

    private void validateFilter(HistoryFilter filter)
            throws SQLException {

        if (filter == null) {

            throw new IllegalArgumentException(
                    "Os filtros não podem ser nulos."
            );
        }

        if (filter.getAnimalId() != null) {

            if (animalDAO.findById(filter.getAnimalId()) == null) {

                throw new IllegalArgumentException(
                        "Animal não encontrado."
                );
            }
        }

        if (filter.getStartDate() != null
                && filter.getEndDate() != null
                && filter.getStartDate()
                .isAfter(filter.getEndDate())) {

            throw new IllegalArgumentException(
                    "A data inicial não pode ser posterior à data final."
            );
        }

        if (filter.getSort() == null) {

            throw new IllegalArgumentException(
                    "Ordenação inválida."
            );
        }
    }

    private void validatePagination(
            int page,
            int pageSize) {

        if (page < 1) {

            throw new IllegalArgumentException(
                    "A página deve ser maior que zero."
            );
        }

        if (pageSize < 1 || pageSize > MAX_PAGE_SIZE) {

            throw new IllegalArgumentException(
                    "A quantidade por página deve estar entre 1 e "
                            + MAX_PAGE_SIZE + "."
            );
        }
    }

    public PageResult<ObservationHistoryEntry> getHistory(
            int trainerId,
            HistoryFilter filter,
            int page,
            int pageSize) throws SQLException {

        validatePagination(page, pageSize);

        validateFilter(filter);

        return observationDAO.findHistory(
                trainerId,
                filter,
                page,
                pageSize
        );
    }

    public PageResult<ObservationHistoryEntry> getHistory(
            int trainerId,
            HistoryFilter filter,
            int page) throws SQLException {

        return getHistory(
                trainerId,
                filter,
                page,
                DEFAULT_PAGE_SIZE
        );
    }

    public ObservationHistoryEntry getObservationDetails(
            int trainerId,
            int observationId) throws SQLException {

        if (observationId < 1) {

            throw new IllegalArgumentException(
                    "ID da observação inválido."
            );
        }

        ObservationHistoryEntry entry =
                observationDAO.findHistoryEntryById(
                        trainerId,
                        observationId
                );

        if (entry == null) {

            throw new IllegalArgumentException(
                    "Observação não encontrada."
            );
        }

        return entry;
    }

    public void setFavorite(
            int trainerId,
            int observationId,
            boolean favorite) throws SQLException {

        if (observationId < 1) {

            throw new IllegalArgumentException(
                    "ID da observação inválido."
            );
        }

        boolean updated = observationDAO.updateFavorite(
                trainerId,
                observationId,
                favorite
        );

        if (!updated) {

            ObservationHistoryEntry entry =
                    getObservationDetails(
                            trainerId,
                            observationId
                    );

            if (entry.getObservation().isFavorite() != favorite) {

                throw new IllegalStateException(
                        "Não foi possível atualizar o favorito."
                );
            }
        }
    }

    public void favoriteObservation(
            int trainerId,
            int observationId) throws SQLException {

        setFavorite(
                trainerId,
                observationId,
                true
        );
    }

    public void unfavoriteObservation(
            int trainerId,
            int observationId) throws SQLException {

        setFavorite(
                trainerId,
                observationId,
                false
        );
    }

    public HistoryFilter createDefaultFilter() {

        HistoryFilter filter = new HistoryFilter();

        filter.setSort(HistorySort.NEWEST_FIRST);

        return filter;
    }
}