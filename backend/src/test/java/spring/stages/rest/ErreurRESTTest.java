package spring.stages.rest;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.ServletException;
import spring.stages.controller.ErreurAdvice;
import spring.stages.exception.IntrouvableException;
import spring.stages.service.ServiceTest;

public class ErreurRESTTest extends ServiceTest {

    @Autowired
    private ErreurAdvice erreurAdvice;

    // The page handler leaves the exception alone: the future REST handler will turn it into JSON
    @Test
    public void lesControleursRestNeSontPasConcernes() {
        MockMvc rest = MockMvcBuilders.standaloneSetup(new FauxRESTController())
                .setControllerAdvice(erreurAdvice).build();

        ServletException e = assertThrows(ServletException.class, () -> rest.perform(get("/faux-rest")));
        assertThrows(IntrouvableException.class, () -> {
            throw e.getCause();
        });
    }

    // Takes the place of the future REST controllers, used only by this test
    @RestController
    static class FauxRESTController {

        @GetMapping("/faux-rest")
        public String trouver() {
            throw new IntrouvableException("Stage introuvable");
        }
    }
}
