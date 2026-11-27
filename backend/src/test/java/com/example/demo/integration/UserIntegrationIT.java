package com.example.demo.integration;

import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;



import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;




import org.springframework.test.context.ActiveProfiles;



import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;





/**
 test d'integration 
*/





@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserIntegrationIT {





    @Autowired
    private MockMvc mockMvc;





    @Autowired
    private UserRepository userRepository;





    private static final String ALICE =
            "{\"nom\":\"Alice\",\"email\":\"alice@mail.com\",\"role\":\"USER\"}";






    @BeforeEach
    void cleanDatabase() {
        userRepository.deleteAll();
    }







    
    @Test
    void create_thenRead_returnsPersistedUser() throws Exception {



        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content(ALICE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists());





        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())

                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].email").value("alice@mail.com"));
    }







    @Test
    void update_persistsChanges() throws Exception {
       
       
        String created = mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON).content(ALICE))
                .andReturn().getResponse().getContentAsString();
        String id = created.replaceAll(".*\"id\":(\\d+).*", "$1");

      
      
        mockMvc.perform(put("/users/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Alice B\",\"email\":\"alice@mail.com\",\"role\":\"ADMIN\"}"))
                .andExpect(status().isOk());




        mockMvc.perform(get("/users/" + id))
                .andExpect(jsonPath("$.nom").value("Alice B"))
                .andExpect(jsonPath("$.role").value("ADMIN"));




    }









    
    @Test
    void delete_removesUser() throws Exception {
        String created = mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON).content(ALICE))
      
                .andReturn().getResponse().getContentAsString();
      
        String id = created.replaceAll(".*\"id\":(\\d+).*", "$1");



        mockMvc.perform(delete("/users/" + id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/users/" + id)).andExpect(status().isNotFound());
  
  
  
    }







    @Test
    void create_duplicateEmail_returns409() throws Exception {
        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content(ALICE))
    
                .andExpect(status().isCreated());
   
   
   
        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content(ALICE))
                .andExpect(status().isConflict());



    }








    @Test
    void invalidAndMissing_returnErrors() throws Exception {
     
        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"\",\"email\":\"abc\",\"role\":\"USER\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/users/999999")).andExpect(status().isNotFound());
    
    
    
    }






}