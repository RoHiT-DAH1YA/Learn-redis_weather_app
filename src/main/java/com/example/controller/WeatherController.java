package com.example.controller;

import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.example.model.WeatherApiRequestEntity;

@RestController
public class WeatherController {
	
	@Value("${WEATHER_API_URL}")
	private String WEATHER_API_URL;
	
	@Value("${WEATHER_API_KEY}")
	private String WEATHER_API_KEY;
	
	@Autowired
	RestTemplate restTemplate;
	@Autowired
	RedisTemplate<String, String> redis;
	@Autowired
	private ObjectMapper objectMapper;
	
	@GetMapping("/hello")
	public String hello() {
		System.out.println(WEATHER_API_KEY);
		System.out.println(WEATHER_API_URL);
		
		return "Hello!";
	}

	@GetMapping("/weather/{place}")
	public Object getWeather(@PathVariable String place) {
		String data = redis.opsForValue().get(place);
		if(data != null) {
			try {
		        ObjectNode jsonNode = (ObjectNode) objectMapper.readTree(data);
		        jsonNode.put("redis", true);
		        return jsonNode;
		    } catch (JsonProcessingException e) {
		        throw new RuntimeException("Error parsing JSON", e);
		    }
		}
	
	    HttpHeaders headers = new HttpHeaders();
	    headers.set("q", place);
	    headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
	    headers.set("key", WEATHER_API_KEY);
	    
	    String urlTemplate = UriComponentsBuilder.fromUriString(WEATHER_API_URL + "/current.json")
	            .queryParam("q", place)
	            .queryParam("key", WEATHER_API_KEY)
	            .encode()
	            .toUriString();

	    HttpEntity<String> entity = new HttpEntity<>(headers);

	    ResponseEntity<String> response = restTemplate.exchange(
	        urlTemplate, 
	        HttpMethod.GET, 
	        entity, 
	        String.class
	    );
	    String result = response.getBody();
	    redis.opsForValue().set(place, result);
	    
	    try {
	        ObjectNode jsonNode = (ObjectNode) objectMapper.readTree(result);
	        jsonNode.put("redis", true);
	        return jsonNode;
	    } catch (JsonProcessingException e) {
	        throw new RuntimeException("Error parsing JSON", e);
	    }
	}
}
