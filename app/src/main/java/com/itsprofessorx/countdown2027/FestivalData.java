package com.itsprofessorx.countdown2027;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Comprehensive 2027 (plus 2028 rollover) multi-faith & regional festival calendar:
 * Hindu, Islamic, Christian, Sikh, Jain, Buddhist, Jewish, Parsi/Zoroastrian, Bahá'í,
 * National & Regional cultural observances. Always evaluated in IST (Asia/Kolkata).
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
            // --- January 2027 ---
            f("Global New Year's Day", "2027-01-01", "International", false),
            f("Isra and Mi'raj", "2027-01-05", "Islamic", true),
            f("Epiphany", "2027-01-06", "Christian", false),
            f("Lohri", "2027-01-13", "Punjab & North India / Cultural", false),
            f("Maghi", "2027-01-14", "Sikh", false),
            f("Ganga Sagar Mela", "2027-01-14", "West Bengal / Hindu", false),
            f("Makar Sankranti / Pongal", "2027-01-15", "Pan-India / Hindu", false),
            f("Bhogali Bihu (Magh Bihu)", "2027-01-15", "Assam / Cultural", false),
            f("Poush Parbon", "2027-01-15", "West Bengal / Cultural", false),
            f("Guru Gobind Singh Ji Jayanti", "2027-01-15", "Sikh", false),
            f("Tu BiShvat", "2027-01-23", "Jewish", false),
            f("Republic Day (India)", "2027-01-26", "National / India", false),
            f("Shab-e-Barat", "2027-01-24", "Islamic", true),

            // --- February 2027 ---
            f("Lunar New Year (Spring Festival)", "2027-02-06", "East & Southeast Asia", false),
            f("Losar (Tibetan New Year)", "2027-02-07", "Buddhist", true),
            f("Ramadan Begins", "2027-02-08", "Islamic", true),
            f("Ash Wednesday", "2027-02-10", "Christian", false),
            f("Vasant Panchami / Saraswati Puja", "2027-02-11", "Pan-India / Hindu", false),
            f("Chhatrapati Shivaji Maharaj Jayanti", "2027-02-19", "Maharashtra / Cultural", false),
            f("Magha Puja", "2027-02-20", "Buddhist", false),

            // --- March 2027 ---
            f("Laylat al-Qadr", "2027-03-06", "Islamic", true),
            f("Maha Shivaratri", "2027-03-06", "Pan-India / Hindu", false),
            f("Eid al-Fitr", "2027-03-10", "Islamic", true),
            f("Nanakshahi New Year", "2027-03-14", "Sikh", false),
            f("Navroz / Parsi New Year", "2027-03-21", "Parsi / Zoroastrian", false),
            f("Naw-Rúz", "2027-03-21", "Bahá'í", false),
            f("Palm Sunday", "2027-03-21", "Christian", false),
            f("Holika Dahan", "2027-03-21", "Pan-India / Hindu", false),
            f("Holi / Dol Jatra", "2027-03-22", "Pan-India / Hindu", false),
            f("Purim", "2027-03-22", "Jewish", false),
            f("Hola Mohalla", "2027-03-23", "Sikh", false),
            f("Good Friday", "2027-03-26", "Christian", false),
            f("Easter Sunday (Western)", "2027-03-28", "Christian", false),

            // --- April 2027 ---
            f("Ugadi / Gudi Padwa / Chaitra Navratri", "2027-04-07", "Pan-India / Hindu", false),
            f("Basanti Puja", "2027-04-13", "West Bengal / Hindu", false),
            f("Charak Puja", "2027-04-14", "West Bengal / Hindu", false),
            f("Vaisakhi", "2027-04-14", "Sikh & Punjab", false),
            f("Ambedkar Jayanti", "2027-04-14", "National / India", false),
            f("Poila Boishakh (Bengali New Year)", "2027-04-15", "West Bengal / Cultural", false),
            f("Rongali Bihu (Bohag Bihu)", "2027-04-15", "Assam / Cultural", false),
            f("Rama Navami", "2027-04-15", "Pan-India / Hindu", false),
            f("Mahavir Jayanti", "2027-04-19", "Jain", false),
            f("Hanuman Jayanti", "2027-04-20", "Pan-India / Hindu", false),
            f("Passover (Pesach)", "2027-04-21", "Jewish", false),
            f("Festival of Ridván Begins", "2027-04-21", "Bahá'í", false),

            // --- May 2027 ---
            f("Labour Day / May Day", "2027-05-01", "International", false),
            f("Orthodox Easter", "2027-05-02", "Christian (Orthodox)", false),
            f("Ascension Day", "2027-05-06", "Christian", false),
            f("Rabindra Jayanti", "2027-05-07", "West Bengal / Cultural", false),
            f("Akshaya Tritiya", "2027-05-09", "Hindu & Jain", false),
            f("Day of Arafah", "2027-05-16", "Islamic", true),
            f("Pentecost", "2027-05-16", "Christian", false),
            f("Eid al-Adha", "2027-05-17", "Islamic", true),
            f("Buddha Purnima / Vesak", "2027-05-20", "Buddhist & Hindu", false),

            // --- June 2027 ---
            f("Islamic New Year (1449 AH)", "2027-06-06", "Islamic", true),
            f("Martyrdom of Guru Arjan Dev", "2027-06-08", "Sikh", false),
            f("Jamai Shashti", "2027-06-10", "West Bengal / Cultural", false),
            f("Shavuot", "2027-06-10", "Jewish", false),
            f("Ashura", "2027-06-15", "Islamic", true),

            // --- July 2027 ---
            f("Rath Yatra", "2027-07-05", "Odisha & West Bengal / Hindu", false),
            f("Guru Purnima", "2027-07-18", "Hindu, Jain & Buddhist", false),
            f("Asalha Puja (Dhamma Day)", "2027-07-18", "Buddhist", false),

            // --- August 2027 ---
            f("Nag Panchami", "2027-08-06", "Pan-India / Hindu", false),
            f("Tisha B'Av", "2027-08-12", "Jewish", false),
            f("Mawlid an-Nabi", "2027-08-14", "Islamic", true),
            f("Independence Day (India)", "2027-08-15", "National / India", false),
            f("Parsi New Year (Shenshai)", "2027-08-15", "Parsi / Zoroastrian", false),
            f("Raksha Bandhan", "2027-08-17", "Pan-India / Hindu", false),
            f("Khordad Sal", "2027-08-20", "Parsi / Zoroastrian", false),
            f("Krishna Janmashtami", "2027-08-25", "Pan-India / Hindu", false),
            f("Paryushan Parva Begins", "2027-08-28", "Jain", false),

            // --- September 2027 ---
            f("Ganesh Chaturthi", "2027-09-04", "Pan-India / Hindu", false),
            f("Samvatsari (Jain Forgiveness Day)", "2027-09-05", "Jain", false),
            f("Onam (Thiruvonam)", "2027-09-12", "Kerala / Cultural", false),
            f("Vishwakarma Puja", "2027-09-17", "West Bengal & India / Hindu", false),
            f("Mahalaya", "2027-09-29", "West Bengal / Hindu", false),
            f("Sharad Navratri Begins", "2027-09-30", "Pan-India / Hindu", false),

            // --- October 2027 ---
            f("Rosh Hashanah", "2027-10-01", "Jewish", false),
            f("Gandhi Jayanti", "2027-10-02", "National / India", false),
            f("Durga Puja (Maha Shashthi)", "2027-10-05", "West Bengal / Hindu", false),
            f("Maha Saptami", "2027-10-06", "West Bengal / Hindu", false),
            f("Maha Ashtami", "2027-10-07", "West Bengal / Hindu", false),
            f("Dussehra / Maha Navami", "2027-10-09", "Pan-India / Hindu", false),
            f("Vijayadashami", "2027-10-10", "West Bengal / Hindu", false),
            f("Yom Kippur", "2027-10-10", "Jewish", false),
            f("Kojagari Lakshmi Puja", "2027-10-14", "West Bengal / Hindu", false),
            f("Sukkot", "2027-10-15", "Jewish", false),
            f("Karwa Chauth", "2027-10-18", "North India / Hindu", false),
            f("Simchat Torah", "2027-10-23", "Jewish", false),
            f("Dhanteras", "2027-10-27", "Pan-India / Hindu", false),
            f("Kali Puja / Naraka Chaturdashi", "2027-10-28", "Pan-India / Hindu", false),
            f("Diwali / Mahavir Nirvana / Bandi Chhor Divas", "2027-10-29", "Hindu, Jain & Sikh", false),
            f("Govardhan Puja", "2027-10-30", "Pan-India / Hindu", false),
            f("Birth of Bahá'u'lláh", "2027-10-30", "Bahá'í", false),
            f("Bhai Dooj / Bhai Phonta", "2027-10-31", "Pan-India / Hindu", false),

            // --- November 2027 ---
            f("All Saints' Day", "2027-11-01", "Christian", false),
            f("Jnana Panchami", "2027-11-03", "Jain", false),
            f("Chhath Puja", "2027-11-04", "Bihar, Jharkhand & UP / Hindu", false),
            f("Jagaddhatri Puja", "2027-11-08", "West Bengal / Hindu", false),
            f("Tulsi Vivah", "2027-11-10", "Pan-India / Hindu", false),
            f("Dev Deepawali", "2027-11-14", "Pan-India / Hindu", false),
            f("Guru Nanak Gurpurab", "2027-11-14", "Sikh", false),
            f("Nabanna", "2027-11-17", "West Bengal / Cultural", false),
            f("Martyrdom of Guru Tegh Bahadur", "2027-11-24", "Sikh", false),

            // --- December 2027 ---
            f("Hornbill Festival (Opening)", "2027-12-01", "Nagaland / Cultural", false),
            f("Bodhi Day", "2027-12-08", "Buddhist", false),
            f("Christmas Eve", "2027-12-24", "Christian", false),
            f("Hanukkah", "2027-12-24", "Jewish", false),
            f("Christmas Day", "2027-12-25", "Christian", false),
            f("Boxing Day", "2027-12-26", "Christian / International", false),

            // --- 2028 rollover ---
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
                if (sb.length() > 0) sb.append(" · ");
                sb.append(fest.name);
                if (fest.region != null) {
                    sb.append(" (").append(fest.region).append(")");
                }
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
