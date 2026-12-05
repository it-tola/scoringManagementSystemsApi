package com.kh.rupp_dev.boukryuniversity.config;

import com.kh.rupp_dev.boukryuniversity.constant.AutoAttendanceAction;
import com.kh.rupp_dev.boukryuniversity.constant.HolidayType;
import com.kh.rupp_dev.boukryuniversity.dto.response.HolidaySeedResponse;
import com.kh.rupp_dev.boukryuniversity.entity.HolidayConfig;
import com.kh.rupp_dev.boukryuniversity.repository.HolidayConfigRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CambodiaHolidayCalendarSeeder {

    private static final List<Integer> SUPPORTED_YEARS = List.of(2026, 2027);
    private final HolidayConfigRepository holidayConfigRepository;

    public List<Integer> supportedYears() {
        return SUPPORTED_YEARS;
    }

    @Transactional
    public HolidaySeedResponse seed(int year) {
        if (!SUPPORTED_YEARS.contains(year)) {
            throw new IllegalArgumentException("No verified Cambodia holiday calendar is bundled for " + year
                    + ". Supported years: " + SUPPORTED_YEARS);
        }

        List<SeedHoliday> calendar = year == 2026 ? calendar2026() : calendar2027();
        int created = 0;
        int existing = 0;
        for (SeedHoliday entry : calendar) {
            LocalDate start = LocalDate.of(year, entry.startMonth(), entry.startDay());
            LocalDate end = LocalDate.of(year, entry.endMonth(), entry.endDay());
            var prior = holidayConfigRepository.findFirstByNameEnAndStartDateAndEndDateAndTypeAndDepartmentIsNull(
                    entry.nameEn(), start, end, HolidayType.KHMER_PUBLIC_HOLIDAY
            );
            if (prior.isPresent()) {
                existing++;
                continue;
            }

            HolidayConfig holiday = new HolidayConfig();
            holiday.setNameEn(entry.nameEn());
            holiday.setNameKh(entry.nameKh());
            holiday.setStartDate(start);
            holiday.setEndDate(end);
            holiday.setType(HolidayType.KHMER_PUBLIC_HOLIDAY);
            holiday.setAutoAttendanceAction(AutoAttendanceAction.SKIP);
            holiday.setActive(true);
            holiday.setSeeded(true);
            holidayConfigRepository.save(holiday);
            created++;
        }

        return HolidaySeedResponse.builder()
                .year(year)
                .createdCount(created)
                .existingCount(existing)
                .supportedYears(SUPPORTED_YEARS)
                .build();
    }

    private List<SeedHoliday> calendar2026() {
        return List.of(
                day("International New Year's Day", "ទិវាចូលឆ្នាំសកល", 1, 1),
                day("Victory over Genocide Regime Day", "ទិវាជ័យជម្នះលើរបបប្រល័យពូជសាសន៍", 1, 7),
                day("International Women's Day", "ទិវានារីអន្តរជាតិ", 3, 8),
                span("Khmer New Year", "ពិធីបុណ្យចូលឆ្នាំថ្មី ប្រពៃណីជាតិខ្មែរ", 4, 14, 4, 16),
                day("International Labour Day and Visak Bochea Day", "ទិវាពលកម្មអន្តរជាតិ និងទិវាបុណ្យវិសាខបូជា", 5, 1),
                day("Royal Ploughing Ceremony", "ព្រះរាជពិធីច្រត់ព្រះនង្គ័ល", 5, 5),
                day("King Norodom Sihamoni's Birthday", "ព្រះរាជពិធីបុណ្យចម្រើនព្រះជន្មព្រះមហាក្សត្រ", 5, 14),
                day("Queen Mother Norodom Monineath Sihanouk's Birthday", "ព្រះរាជពិធីបុណ្យចម្រើនព្រះជន្មសម្តេចព្រះមហាក្សត្រី", 6, 18),
                day("Constitution Day", "ទិវាប្រកាសរដ្ឋធម្មនុញ្ញ", 9, 24),
                span("Pchum Ben Festival", "ពិធីបុណ្យភ្ជុំបិណ្ឌ", 10, 10, 10, 12),
                day("Commemoration Day of King Father Norodom Sihanouk", "ទិវាប្រារព្ធព្រះរាជពិធីគោរពព្រះវិញ្ញាណក្ខន្ធ ព្រះបរមរតនកោដ្ឋ", 10, 15),
                day("King Norodom Sihamoni's Coronation Day", "ព្រះរាជពិធីគ្រងព្រះបរមរាជសម្បត្តិ", 10, 29),
                day("National Independence Day", "ទិវាបុណ្យឯករាជ្យជាតិ", 11, 9),
                span("Water Festival", "ព្រះរាជពិធីបុណ្យអុំទូក បណ្ដែតប្រទីប និងសំពះព្រះខែ អកអំបុក", 11, 23, 11, 25),
                day("Cambodia Peace Day", "ទិវាសន្តិភាពនៅកម្ពុជា", 12, 29)
        );
    }

    private List<SeedHoliday> calendar2027() {
        return List.of(
                day("International New Year's Day", "ទិវាចូលឆ្នាំសកល", 1, 1),
                day("Victory over Genocide Regime Day", "ទិវាជ័យជម្នះលើរបបប្រល័យពូជសាសន៍", 1, 7),
                day("International Women's Day", "ទិវានារីអន្តរជាតិ", 3, 8),
                span("Khmer New Year", "ពិធីបុណ្យចូលឆ្នាំថ្មី ប្រពៃណីជាតិខ្មែរ", 4, 14, 4, 16),
                day("International Labour Day", "ទិវាពលកម្មអន្តរជាតិ", 5, 1),
                day("King Norodom Sihamoni's Birthday", "ព្រះរាជពិធីបុណ្យចម្រើនព្រះជន្មព្រះមហាក្សត្រ", 5, 14),
                day("Visak Bochea Day", "ពិធីបុណ្យវិសាខបូជា", 5, 20),
                day("Royal Ploughing Ceremony", "ព្រះរាជពិធីច្រត់ព្រះនង្គ័ល", 5, 24),
                day("Queen Mother Norodom Monineath Sihanouk's Birthday", "ព្រះរាជពិធីបុណ្យចម្រើនព្រះជន្មសម្តេចព្រះមហាក្សត្រី", 6, 18),
                day("Constitution Day", "ទិវាប្រកាសរដ្ឋធម្មនុញ្ញ", 9, 24),
                span("Pchum Ben Festival", "ពិធីបុណ្យភ្ជុំបិណ្ឌ", 9, 29, 10, 1),
                day("Commemoration Day of King Father Norodom Sihanouk", "ទិវាប្រារព្ធព្រះរាជពិធីគោរពព្រះវិញ្ញាណក្ខន្ធ ព្រះបរមរតនកោដ្ឋ", 10, 15),
                day("King Norodom Sihamoni's Coronation Day", "ព្រះរាជពិធីគ្រងព្រះបរមរាជសម្បត្តិ", 10, 29),
                day("National Independence Day", "ទិវាបុណ្យឯករាជ្យជាតិ", 11, 9),
                span("Water Festival", "ព្រះរាជពិធីបុណ្យអុំទូក បណ្ដែតប្រទីប និងសំពះព្រះខែ អកអំបុក", 11, 12, 11, 14),
                day("Cambodia Peace Day", "ទិវាសន្តិភាពនៅកម្ពុជា", 12, 29)
        );
    }

    private SeedHoliday day(String en, String kh, int month, int day) {
        return new SeedHoliday(en, kh, month, day, month, day);
    }

    private SeedHoliday span(String en, String kh, int startMonth, int startDay, int endMonth, int endDay) {
        return new SeedHoliday(en, kh, startMonth, startDay, endMonth, endDay);
    }

    private record SeedHoliday(String nameEn, String nameKh, int startMonth, int startDay, int endMonth, int endDay) { }
}
