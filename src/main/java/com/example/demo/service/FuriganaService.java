package com.example.demo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.example.demo.entity.Reward;
import com.example.demo.entity.Task;
import com.example.demo.repository.RewardsRepository;
import com.example.demo.repository.TasksRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class FuriganaService {

	@Autowired
	RewardsRepository rewardRepo;
	@Autowired
	TasksRepository taskRepo;

	@Value("${yahoo.client.id}")
	private String clientId;

	private final RestTemplate restTemplate = new RestTemplate();
	private final ObjectMapper mapper = new ObjectMapper();

	public String toHiragana(String text) {
		if (text == null || text.isBlank())
			return text;

		try {
			String url = "https://jlp.yahooapis.jp/FuriganaService/V2/furigana";

			// リクエストボディ
			String requestBody = """
					{
					  "id": "1",
					  "jsonrpc": "2.0",
					  "method": "jlp.furiganaservice.furigana",
					  "params": {
					    "q": "%s",
					    "grade": 1
					  }
					}
					""".formatted(text);

			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			headers.set("User-Agent", "Yahoo AppID: " + clientId);

			System.out.println("Using clientId: " + clientId);

			HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

			ResponseEntity<String> response = restTemplate.exchange(
					url, HttpMethod.POST, entity, String.class);

			// レスポンスのパース
			JsonNode root = mapper.readTree(response.getBody());
			JsonNode wordList = root.path("result").path("word");

			StringBuilder hiragana = new StringBuilder();
			for (JsonNode word : wordList) {
				String furigana = word.path("furigana").asText("");
				String surface = word.path("surface").asText("");
				hiragana.append(furigana.isBlank() ? surface : furigana);
			}

			return hiragana.toString();

		} catch (Exception e) {
			System.out.println("Yahoo API変換失敗: " + e.getMessage());
			return text;
		}
	}

	public void convertRewardsToHiragana(List<Reward> rewards) {

	    for (Reward r : rewards) {

	        if (r.getNameHiragana() == null || r.getNameHiragana().isBlank()) {
	            String hiragana = toHiragana(r.getName());
	            r.setNameHiragana(hiragana);
	            r.setDisplayName(hiragana);
	            continue;
	        }

	        String newHiragana = toHiragana(r.getName());
	        if (!newHiragana.equals(r.getNameHiragana())) {
	            r.setNameHiragana(newHiragana);
	        }

	        r.setDisplayName(r.getNameHiragana());
	    }
	}



	public void convertRewardToHiragana(Reward r) {
		if (r.getNameHiragana() == null || r.getNameHiragana().isBlank()) {
			r.setNameHiragana(toHiragana(r.getName()));
			r.setDisplayName(r.getNameHiragana());
			return;
		}

		String newHiragana = toHiragana(r.getName());
		if (!newHiragana.equals(r.getNameHiragana())) {
			r.setNameHiragana(newHiragana);
		}
		r.setDisplayName(r.getNameHiragana());
	}

	public void convertTasksToHiragana(List<Task> tasks) {
		boolean updated = false;

		for (Task t : tasks) {

			if (t.getNameHiragana() == null || t.getNameHiragana().isBlank()) {
				t.setNameHiragana(toHiragana(t.getTitle()));
				updated = true;
			} else {
				String newHiragana = toHiragana(t.getTitle());
				if (!newHiragana.equals(t.getNameHiragana())) {
					t.setNameHiragana(newHiragana);
					updated = true;
				}
			}
			t.setDisplayTitle(t.getNameHiragana());
		}

		if (updated) {
			taskRepo.saveAll(tasks);
		}
	}

	public void convertTaskToHiragana(Task t) {
	    if (t.getNameHiragana() == null || t.getNameHiragana().isBlank()) {
	        String hiragana = toHiragana(t.getTitle());
	        t.setNameHiragana(hiragana);
	        t.setDisplayTitle(hiragana);
	        return;
	    }

	    String newHiragana = toHiragana(t.getTitle());
	    if (!newHiragana.equals(t.getNameHiragana())) {
	        t.setNameHiragana(newHiragana);
	    }
	    t.setDisplayTitle(t.getNameHiragana());
	}


}