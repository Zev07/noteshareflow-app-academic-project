package NoteShare.backend.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EmailService {

    public void sendResetLink(String to, String token) {
        log.info("""

                ===================================================================
                [PASSWORD RESET] e-mail destino: {}
                Use este token (válido por 15 minutos) em POST /api/auth/reset-password:
                {}
                ===================================================================
                """, to, token);
    }
}
