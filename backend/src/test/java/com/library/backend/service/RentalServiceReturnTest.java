package com.library.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.library.backend.entity.Book;
import com.library.backend.entity.Rental;
import com.library.backend.entity.User;
import com.library.backend.entity.enums.RentalStatus;
import com.library.backend.repository.BookRepository;
import com.library.backend.repository.RentalRepository;
import com.library.backend.repository.UserRepository;
import com.library.backend.repository.WalletRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class RentalServiceReturnTest {

    private final RentalRepository rentals = mock(RentalRepository.class);
    private final RentalService service = new RentalService(rentals, mock(BookRepository.class),
            mock(UserRepository.class), mock(WalletService.class), mock(WalletRepository.class),
            mock(NotificationService.class));

    @ParameterizedTest
    @EnumSource(value = RentalStatus.class, names = { "REQUESTED", "REJECTED" })
    void bookThatNeverLeftCannotBeReturned(RentalStatus status) {
        Rental rental = rental(status);

        assertThatThrownBy(() -> service.returnBook(1L)).isInstanceOf(RuntimeException.class);
        assertThat(rental.getBook().getAvailableStock()).isEqualTo(3);
    }

    @Test
    void approvedRentalIsReturnedToStock() {
        Rental rental = rental(RentalStatus.APPROVED);

        service.returnBook(1L);

        assertThat(rental.getStatus()).isEqualTo(RentalStatus.RETURNED);
        assertThat(rental.getBook().getAvailableStock()).isEqualTo(4);
    }

    private Rental rental(RentalStatus status) {
        Book book = new Book();
        book.setAvailableStock(3);
        Rental rental = new Rental();
        rental.setBook(book);
        rental.setUser(new User());
        rental.setStatus(status);
        rental.setDueDate(LocalDate.now().plusDays(5));
        when(rentals.findById(1L)).thenReturn(Optional.of(rental));
        when(rentals.save(any())).thenAnswer(call -> call.getArgument(0));
        return rental;
    }
}
