package com.itsprofessorx.countdown2027;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Complete 2026 & 2027 festival calendar with region tags and tentative lunar markers.
 * Always evaluated against IST (Asia/Kolkata) calendar dates.
 */
public final class FestivalData {
    public static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    public static final class Festival {
        public final String name;
        public final LocalDate date;
        public final String region;
        public final boolean tentative;

        Festival(String name, String isoDate, String region, boolean tentative) {
            this.name = name;
            this.date = LocalDate.parse(isoDate);
            this.region = region;
            this.tentative = tentative;
        }
    }

    public static final class UpcomingFestival {
        public final Festival festival;
        public final long diffDays;

        UpcomingFestival(Festival festival, long diffDays) {
            this.festival = festival;
            this.diffDays = diffDays;
        }
    }

    private static final Festival[] ALL = {
            // 2026
            f("New Year", "2026-01-01", null, false),
            f("Lohri", "2026-01-13", null, false),
            f("Makar Sankranti", "2026-01-14", null, false),
            f("Pongal", "2026-01-15", null, false),
            f("Basant Panchami", "2026-01-23", null, false),
            f("Republic Day", "2026-01-26", null, false),
            f("Maha Shivratri", "2026-02-15", null, false),
            f("Holika Dahan", "2026-03-03", null, false),
            f("Holi", "2026-03-04", null, false),
            f("Chaitra Navratri Begins", "2026-03-19", null, false),
            f("Eid al-Fitr", "2026-03-21", null, false),
            f("Ugadi", "2026-03-22", null, false),
            f("Gudi Padwa", "2026-03-22", null, false),
            f("Ram Navami", "2026-03-26", null, false),
            f("Hanuman Jayanti", "2026-04-02", null, false),
            f("Good Friday", "2026-04-03", null, false),
            f("Easter Sunday", "2026-04-05", null, false),
            f("Baisakhi", "2026-04-13", null, false),
            f("Ambedkar Jayanti", "2026-04-14", null, false),
            f("Mahavir Jayanti", "2026-04-25", null, false),
            f("Labour Day", "2026-05-01", null, false),
            f("Buddha Purnima", "2026-05-01", null, false),
            f("Eid al-Adha", "2026-06-17", null, false),
            f("Muharram", "2026-07-06", null, false),
            f("Jagannath Rath Yatra", "2026-07-16", null, false),
            f("Guru Purnima", "2026-07-29", null, false),
            f("Raksha Bandhan", "2026-08-09", null, false),
            f("Independence Day", "2026-08-15", null, false),
            f("Janmashtami", "2026-08-16", null, false),
            f("Onam", "2026-08-26", null, false),
            f("Ganesh Chaturthi", "2026-09-14", null, false),
            f("Vishwakarma Puja", "2026-09-17", null, false),
            f("Gandhi Jayanti", "2026-10-02", null, false),
            f("Sharad Navratri Begins", "2026-10-08", null, false),
            f("Dussehra", "2026-10-16", null, false),
            f("Karva Chauth", "2026-10-20", null, false),
            f("Dhanteras", "2026-10-29", null, false),
            f("Naraka Chaturdashi", "2026-10-30", null, false),
            f("Diwali", "2026-10-31", null, false),
            f("Govardhan Puja", "2026-11-01", null, false),
            f("Bhai Dooj", "2026-11-02", null, false),
            f("Guru Nanak Jayanti", "2026-11-24", null, false),
            f("Christmas", "2026-12-25", null, false),
            f("New Year's Eve", "2026-12-31", null, false),

            // 2027
            f("Global New Year's Day", "2027-01-01", "International", false),
            f("Isra and Mi'raj", "2027-01-05", "Islamic", true),
            f("Epiphany", "2027-01-06", "Christian", false),
            f("Ganga Sagar Mela", "2027-01-14", "Kolkata / West Bengal", false),
            f("Lohri", "2027-01-14", "Punjab & North India", false),
            f("Bhogali Bihu (Magh Bihu)", "2027-01-15", "Assam", false),
            f("Guru Gobind Singh Ji Jayanti", "2027-01-15", "Sikh", false),
            f("Makar Sankranti / Pongal", "2027-01-15", "Pan-India / Hindu", false),
            f("Poush Parbon", "2027-01-15", "Kolkata / West Bengal", false),
            f("Republic Day (India)", "2027-01-26", "National / India", false),
            f("Lunar New Year (Spring Festival)", "2027-02-06", "East & Southeast Asia", false),
            f("Ramadan Begins", "2027-02-08", "Islamic", true),
            f("Ash Wednesday", "2027-02-10", "Christian", false),
            f("Saraswati Puja", "2027-02-11", "Kolkata / West Bengal", false),
            f("Vasant Panchami", "2027-02-11", "Pan-India / Hindu", false),
            f("Chhatrapati Shivaji Maharaj Jayanti", "2027-02-19", "Maharashtra", false),
            f("Laylat al-Qadr", "2027-03-06", "Islamic", true),
            f("Maha Shivaratri", "2027-03-06", "Pan-India / Hindu", false),
            f("Eid al-Fitr", "2027-03-10", "Islamic", true),
            f("Nanakshahi New Year", "2027-03-14", "Punjab / Sikh", false),
            f("Navroz / Parsi New Year", "2027-03-21", "Parsi", false),
            f("Dol Jatra", "2027-03-22", "Kolkata / West Bengal", false),
            f("Holi", "2027-03-22", "Pan-India / Hindu", false),
            f("Purim", "2027-03-22", "Jewish", false),
            f("Hola Mohalla", "2027-03-23", "Punjab / Sikh", false),
            f("Good Friday", "2027-03-26", "Christian", false),
            f("Easter Sunday (Western)", "2027-03-28", "Christian", false),
            f("Ugadi / Gudi Padwa", "2027-04-07", "Deccan & Maharashtra / Hindu", false),
            f("Basanti Puja", "2027-04-13", "Kolkata / West Bengal", false),
            f("Charak Puja", "2027-04-14", "Kolkata / West Bengal", false),
            f("Vaisakhi", "2027-04-14", "Punjab / Sikh", false),
            f("Poila Boishakh (Bengali New Year)", "2027-04-15", "Kolkata / West Bengal", false),
            f("Rama Navami", "2027-04-15", "Pan-India / Hindu", false),
            f("Rongali Bihu (Bohag Bihu)", "2027-04-15", "Assam", false),
            f("Mahavir Jayanti", "2027-04-19", "Jain", false),
            f("Hanuman Jayanti", "2027-04-20", "Pan-India / Hindu", false),
            f("Passover (Pesach)", "2027-04-21", "Jewish", false),
            f("Orthodox Easter", "2027-05-02", "Christian", false),
            f("Rabindra Jayanti", "2027-05-07", "Kolkata / West Bengal", false),
            f("Pentecost", "2027-05-16", "Christian", false),
            f("Eid al-Adha", "2027-05-17", "Islamic", true),
            f("Buddha Purnima / Vesak", "2027-05-20", "Buddhist", false),
            f("Islamic New Year (1449 AH)", "2027-06-06", "Islamic", true),
            f("Jamai Shashti", "2027-06-10", "Kolkata / West Bengal", false),
            f("Shavuot", "2027-06-10", "Jewish", false),
            f("Ashura", "2027-06-15", "Islamic", true),
            f("Rath Yatra", "2027-07-05", "West Bengal & Odisha", false),
            f("Mawlid an-Nabi", "2027-08-14", "Islamic", true),
            f("Independence Day (India)", "2027-08-15", "National / India", false),
            f("Raksha Bandhan", "2027-08-17", "Pan-India / Hindu", false),
            f("Krishna Janmashtami", "2027-08-25", "Pan-India / Hindu", false),
            f("Ganesh Chaturthi", "2027-09-04", "Maharashtra & West / Hindu", false),
            f("Onam (Thiruvonam)", "2027-09-12", "Kerala", false),
            f("Vishwakarma Puja", "2027-09-17", "Kolkata / West Bengal", false),
            f("Mahalaya", "2027-09-29", "Kolkata / West Bengal", false),
            f("Rosh Hashanah", "2027-10-01", "Jewish", false),
            f("Durga Puja (Maha Shashthi)", "2027-10-05", "Kolkata / West Bengal", false),
            f("Maha Saptami", "2027-10-06", "Kolkata / West Bengal", false),
            f("Maha Ashtami", "2027-10-07", "Kolkata / West Bengal", false),
            f("Dussehra (Vijayadashami)", "2027-10-09", "Pan-India / Hindu", false),
            f("Maha Navami", "2027-10-09", "Kolkata / West Bengal", false),
            f("Vijayadashami", "2027-10-10", "Kolkata / West Bengal", false),
            f("Yom Kippur", "2027-10-10", "Jewish", false),
            f("Kojagari Lakshmi Puja", "2027-10-14", "Kolkata / West Bengal", false),
            f("Sukkot", "2027-10-15", "Jewish", false),
            f("Karwa Chauth", "2027-10-18", "North India", false),
            f("Kali Puja", "2027-10-28", "Kolkata / West Bengal", false),
            f("Bandi Chhor Divas", "2027-10-29", "Sikh", false),
            f("Diwali (Lakshmi Puja)", "2027-10-29", "Pan-India / Hindu", false),
            f("Bhai Phonta", "2027-10-31", "Kolkata / West Bengal", false),
            f("Chhath Puja", "2027-11-04", "Bihar, Jharkhand & UP", false),
            f("Jagaddhatri Puja", "2027-11-08", "West Bengal / Chandannagar", false),
            f("Guru Nanak Gurpurab", "2027-11-14", "Sikh", false),
            f("Nabanna", "2027-11-17", "West Bengal", false),
            f("Hornbill Festival (Opening)", "2027-12-01", "Nagaland", false),
            f("Bodhi Day", "2027-12-08", "Buddhist", false),
            f("Hanukkah", "2027-12-24", "Jewish", false),
            f("Christmas Day", "2027-12-25", "Christian", false),

            // 2028 rollover
            f("New Year's Day 2028", "2028-01-01", "International", false)
    };

    private static Festival f(String name, String isoDate, String region, boolean tentative) {
        return new Festival(name, isoDate, region, tentative);
    }

    public static LocalDate todayIST() {
        return Instant.now().atZone(IST).toLocalDate();
    }

    public static List<UpcomingFestival> getUpcoming(LocalDate todayIST) {
        List<UpcomingFestival> list = new ArrayList<>();
        for (Festival fest : ALL) {
            long diff = ChronoUnit.DAYS.between(todayIST, fest.date);
            if (diff >= 0) {
                list.add(new UpcomingFestival(fest, diff));
            }
        }
        list.sort(Comparator.comparing((UpcomingFestival u) -> u.festival.date)
                .thenComparing(u -> u.festival.name));
        return list;
    }

    public static String getFestivalNameOn(LocalDate date) {
        StringBuilder sb = new StringBuilder();
        for (Festival fest : ALL) {
            if (fest.date.equals(date)) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(fest.name);
            }
        }
        return sb.length() > 0 ? sb.toString() : null;
    }

    public static boolean hasFestivalOn(LocalDate date) {
        for (Festival fest : ALL) {
            if (fest.date.equals(date)) return true;
        }
        return false;
    }

    private FestivalData() {
    }
}
