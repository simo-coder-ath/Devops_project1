package com.example.demo.controller;

import com.example.demo.dto.UserRequest;
import com.example.demo.dto.UserResponse;
import com.example.demo.exception.EmailAlreadyUsedException;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.model.Role;
import com.example.demo.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 test usercontroller

 */


@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;



    private static final String VALID_JSON =
            "{\"nom\":\"Alice\",\"email\":\"alice@mail.com\",\"role\":\"USER\"}";

   
   
   
   
   
   

    @Test
    void getAll_returns200AndList() throws Exception {



        when(userService.findAll()).thenReturn(
                List.of(new UserResponse(1L, "Alice", "alice@mail.com", Role.USER)));




        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Alice"))
                .andExpect(jsonPath("$[0].role").value("USER"));



    }






    @Test
    void getById_whenMissing_returns404() throws Exception {



        when(userService.findById(99L)).thenThrow(new UserNotFoundException(99L));



        mockMvc.perform(get("/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists());



    }









    @Test
    void create_whenValid_returns201() throws Exception {



        when(userService.create(any(UserRequest.class)))
                .thenReturn(new UserResponse(1L, "Alice", "alice@mail.com", Role.USER));



        mockMvc.perform(post("/users")


                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("alice@mail.com"));




    }






    


    @Test
    void create_whenInvalid_returns400WithFieldErrors() throws Exception {
        String invalid = "{\"nom\":\"\",\"email\":\"abc\",\"role\":\"USER\"}";

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.nom").exists())
                .andExpect(jsonPath("$.errors.email").exists());
    }










    @Test
    void create_whenUnknownRole_returns400() throws Exception {
    
    
    
        String badRole = "{\"nom\":\"A\",\"email\":\"a@b.com\",\"role\":\"BOSS\"}";








        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badRole))
                .andExpect(status().isBadRequest());
    }








    @Test
    void create_whenEmailTaken_returns409() throws Exception {
       
       
        when(userService.create(any(UserRequest.class)))
                .thenThrow(new EmailAlreadyUsedException("alice@mail.com"));



        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
   
   
   
    }







    
    @Test
    void update_whenValid_returns200() throws Exception {
        when(userService.update(eq(1L), any(UserRequest.class)))
                .thenReturn(new UserResponse(1L, "Alice", "alice@mail.com", Role.USER));

        mockMvc.perform(put("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Alice"));
    }







    @Test
    void delete_whenExists_returns204() throws Exception {
   
        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isNoContent());
   
   
   
   
   
   
    }








    @Test
    void delete_whenMissing_returns404() throws Exception {
      
      
      
        doThrow(new UserNotFoundException(99L)).when(userService).delete(99L);



        mockMvc.perform(delete("/users/99"))
                .andExpect(status().isNotFound());
    
    
    
    
    
    
    
    }
}