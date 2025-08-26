package org.example;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.stream.Collectors;

public class CambridgeCrawler {

    public static Word crawlWord(String wordText) throws Exception {
        Word word = new Word();
        word.setWord(wordText);

        // ====== English–English ======
        String urlEn = "https://dictionary.cambridge.org/dictionary/english/" + wordText;
        Document docEn = Jsoup.connect(urlEn).userAgent("Mozilla").get();

        // phonetics
        Element ukPhon = docEn.selectFirst(".uk .pron .ipa");
        Element usPhon = docEn.selectFirst(".us .pron .ipa");
        word.setPhoneticUk(ukPhon != null ? ukPhon.text() : null);
        word.setPhoneticUs(usPhon != null ? usPhon.text() : null);

        // audio UK
        Element ukAudio = docEn.selectFirst(".uk.dpron-i source[type=audio/mpeg]");
        if (ukAudio != null) {
            String audioUrl = ukAudio.attr("src");
            if (!audioUrl.startsWith("http")) {
                audioUrl = "https://dictionary.cambridge.org" + audioUrl;
            }
            String hashName = generateHashName(wordText + "_uk");
            String savedPath = FileDownloader.downloadFile(audioUrl, "downloads/audio", hashName);
            word.setAudioUkPath(savedPath);
        }

        // audio US
        Element usAudio = docEn.selectFirst(".us.dpron-i source[type=audio/mpeg]");
        if (usAudio != null) {
            String audioUrl = usAudio.attr("src");
            if (!audioUrl.startsWith("http")) {
                audioUrl = "https://dictionary.cambridge.org" + audioUrl;
            }
            String hashName = generateHashName(wordText + "_us");
            String savedPath = FileDownloader.downloadFile(audioUrl, "downloads/audio", hashName);
            word.setAudioUsPath(savedPath);
        }

        // definitions EN
        Elements defBlocksEn = docEn.select(".entry-body__el");
        List<WordDefinition> defs = new ArrayList<>();
        for (Element block : defBlocksEn) {
            String wordType = block.selectFirst(".posgram") != null ? block.selectFirst(".posgram").text() : "";

            Elements defEls = block.select(".def-block");
            for (Element def : defEls) {
                String definition = def.selectFirst(".def") != null ? def.selectFirst(".def").text() : "";
                String example = def.selectFirst(".examp") != null ? def.selectFirst(".examp").text() : "";

                WordDefinition wd = new WordDefinition();
                wd.setWord(word);
                wd.setWordType(wordType);
                wd.setDefinition(definition);
                wd.setExample(example);

                defs.add(wd);
            }
        }

        // ====== English–Vietnamese ======
        String urlVi = "https://dictionary.cambridge.org/dictionary/english-vietnamese/" + wordText;
        Document docVi = Jsoup.connect(urlVi).userAgent("Mozilla").get();

        Elements defBlocksVi = docVi.select(".entry-body__el");
        int index = 0;
        for (Element block : defBlocksVi) {
            Elements defEls = block.select(".def-block");
            for (Element def : defEls) {
                if (index < defs.size()) {
                    String vnDef = def.selectFirst(".trans") != null ? def.selectFirst(".trans").text() : "";
                    String vnEx = def.selectFirst(".examp") != null ? def.selectFirst(".examp").text() : "";


                    defs.get(index).setVnDefinition(vnDef);
                    defs.get(index).setVnExample(vnEx);
                }
                index++;
            }
        }

        word.getDefinitions().addAll(defs);
        return word;
    }


    public static void saveWord(Word word) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        session.persist(word);
        tx.commit();
        session.close();
    }

    public static void main(String[] args) throws Exception {
        // Đọc danh sách từ từ file words.txt (mỗi dòng 1 từ)
        List<String> words = readWordsFromFile("words.txt");

        // Cào toàn bộ danh sách từ
        crawlWords(words);
    }

    public static List<String> readWordsFromFile(String filePath) throws Exception {
        return Files.lines(Paths.get(filePath))
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .collect(Collectors.toList());
    }

    public static String generateHashName(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest((input + System.currentTimeMillis()).getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return String.valueOf(UUID.randomUUID().hashCode());
        }
    }

    public static void crawlWords(List<String> words) {
        int batchSize = 100;
        int counter = 0;

        for (String w : words) {
            try {
                Word word = crawlWord(w);
                saveWord(word);
                System.out.println("✅ Saved: " + w);
            } catch (Exception e) {
                System.err.println("❌ Failed: " + w + " → " + e.getMessage());
            }

            counter++;

            // nghỉ ngẫu nhiên 0.5–1.5 giây
            try { Thread.sleep(500 + (long)(Math.random() * 1000)); } catch (InterruptedException ignored) {}

            // sau mỗi batch → nghỉ 5–10 giây
            if (counter % batchSize == 0) {
                try { Thread.sleep(5000 + (long)(Math.random() * 5000)); } catch (InterruptedException ignored) {}
            }
        }
    }
}
