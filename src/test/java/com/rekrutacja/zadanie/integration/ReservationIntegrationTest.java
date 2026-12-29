package com.rekrutacja.zadanie.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:reservations_test",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class ReservationIntegrationTest {

    @Autowired
    MockMvc mvc;

    private static final String URL = "/api/v1/reservations";

    private static final String BODY = """
            {
                "roomName": "Room A",
                "personMakingTheReservation": "Jan Testowy",
                "startReservationDate": "2030-11-10T10:00:00",
                "endReservationDate": "2030-11-10T12:00:00"
            }
            """;

    @Test
    void should_reject_conflict_and_allow_rebooking_after_cancellation()
            throws Exception {

        // given
        String response = mvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reservationStatus").value("ACTIVE"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Number id = JsonPath.read(response, "$.reservationId");

        // próba utworzenia rezerwacji w zajętym terminie
        mvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY))
                .andExpect(status().isConflict());

        // anulowanie rezerwacji
        mvc.perform(patch(URL + "/{id}/cancel", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "cancelledBy": "Jan Testowy"
                                }
                                """))
                .andExpect(status().isOk());

        // sprawdzenie zapisanego statusu w bazie
        mvc.perform(get(URL + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservationStatus")
                        .value("CANCELLED"))
                .andExpect(jsonPath("$.cancelledBy")
                        .value("Jan Testowy"));

        // ponowna rezerwacja zwolnionego terminu
        mvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY))
                .andExpect(status().isCreated());
    }

    @Test
    void should_return_404_for_missing_reservation() throws Exception {
        // when & then
        mvc.perform(get(URL + "/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void should_return_400_for_blank_room_name() throws Exception {
        // given
        String invalidRequest = BODY.replace("Room A", "");

        // when & then
        mvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
