package com.tableorder.auth.service;

import com.tableorder.auth.dto.TableLoginRequest;
import com.tableorder.auth.dto.TokenResponse;
import com.tableorder.auth.jwt.JwtTokenProvider;
import com.tableorder.auth.repository.RefreshTokenRepository;
import com.tableorder.common.exception.BusinessException;
import com.tableorder.store.entity.Store;
import com.tableorder.store.service.StoreService;
import com.tableorder.table.entity.RestaurantTable;
import com.tableorder.table.entity.TableCredential;
import com.tableorder.table.repository.RestaurantTableRepository;
import com.tableorder.table.repository.TableCredentialRepository;
import com.tableorder.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService - tableLogin 단위 테스트")
class AuthServiceTableLoginTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RefreshTokenRepository refreshTokenRepository;
    @Mock
    private StoreService storeService;
    @Mock
    private LoginAttemptService loginAttemptService;
    @Mock
    private JwtTokenProvider jwtTokenProvider;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private RestaurantTableRepository restaurantTableRepository;
    @Mock
    private TableCredentialRepository tableCredentialRepository;

    @InjectMocks
    private AuthService authService;

    @Nested
    @DisplayName("tableLogin()")
    class TableLogin {

        @Test
        @DisplayName("테이블 로그인 성공")
        void success() {
            TableLoginRequest request = new TableLoginRequest("STORE001", 1, "1234");
            Store store = Store.builder().id(1L).storeCode("STORE001").name("테스트 매장").build();
            RestaurantTable table = RestaurantTable.builder()
                    .id(1L).storeId(1L).tableNumber(1).build();
            TableCredential credential = TableCredential.builder()
                    .tableId(1L).storeId(1L).tablePassword("encoded").isConfigured(false).build();

            given(storeService.getStoreByCode("STORE001")).willReturn(store);
            given(restaurantTableRepository.findByStoreIdAndTableNumberAndIsActiveTrue(1L, 1))
                    .willReturn(Optional.of(table));
            given(tableCredentialRepository.findByTableId(1L)).willReturn(Optional.of(credential));
            given(passwordEncoder.matches("1234", "encoded")).willReturn(true);
            given(jwtTokenProvider.generateTableToken(1L, 1L, 1)).willReturn("table-token");

            TokenResponse response = authService.tableLogin(request);

            assertThat(response.getAccessToken()).isEqualTo("table-token");
            assertThat(response.getRole()).isEqualTo("TABLE");
            assertThat(response.getStoreId()).isEqualTo(1L);
            assertThat(credential.getIsConfigured()).isTrue();
            verify(tableCredentialRepository).save(credential);
        }

        @Test
        @DisplayName("테이블 미존재 시 실패")
        void tableNotFound() {
            TableLoginRequest request = new TableLoginRequest("STORE001", 99, "1234");
            Store store = Store.builder().id(1L).storeCode("STORE001").build();

            given(storeService.getStoreByCode("STORE001")).willReturn(store);
            given(restaurantTableRepository.findByStoreIdAndTableNumberAndIsActiveTrue(1L, 99))
                    .willReturn(Optional.empty());

            assertThatThrownBy(() -> authService.tableLogin(request))
                    .isInstanceOf(BusinessException.class);
        }

        @Test
        @DisplayName("비밀번호 불일치 시 실패")
        void wrongPassword() {
            TableLoginRequest request = new TableLoginRequest("STORE001", 1, "wrong");
            Store store = Store.builder().id(1L).storeCode("STORE001").build();
            RestaurantTable table = RestaurantTable.builder().id(1L).storeId(1L).tableNumber(1).build();
            TableCredential credential = TableCredential.builder()
                    .tableId(1L).tablePassword("encoded").build();

            given(storeService.getStoreByCode("STORE001")).willReturn(store);
            given(restaurantTableRepository.findByStoreIdAndTableNumberAndIsActiveTrue(1L, 1))
                    .willReturn(Optional.of(table));
            given(tableCredentialRepository.findByTableId(1L)).willReturn(Optional.of(credential));
            given(passwordEncoder.matches("wrong", "encoded")).willReturn(false);

            assertThatThrownBy(() -> authService.tableLogin(request))
                    .isInstanceOf(BusinessException.class);
        }
    }
}
