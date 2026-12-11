package ua.edu.nupp.kpp.server;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CourseworkTest {
    @Test void f1WithoutExceedanceIsZero() { assertEquals(0.0, RiskCalculator.factor1(20, 25)); }
    @Test void f1ForDemoDataIs52() { assertEquals(52.0, RiskCalculator.factor1(38, 25)); }
    @Test void indexForDemoDataIs593() { assertEquals(59.3, RiskCalculator.calculate(52, 60, 70), 0.001); }
    @Test void indexRejectsFactorAbove100() { assertThrows(IllegalArgumentException.class, () -> RiskCalculator.calculate(101, 10, 10)); }
    @Test void reportedToVerifiedAllowed() { assertTrue(DefectService.isAllowedTransition(DefectState.REPORTED, DefectState.VERIFIED)); }
    @Test void verifiedToRepairScheduledAllowed() { assertTrue(DefectService.isAllowedTransition(DefectState.VERIFIED, DefectState.REPAIR_SCHEDULED)); }
    @Test void repairScheduledToRepairedAllowed() { assertTrue(DefectService.isAllowedTransition(DefectState.REPAIR_SCHEDULED, DefectState.RESOLVED)); }
    @Test void reportedToRepairedRejected() { assertFalse(DefectService.isAllowedTransition(DefectState.REPORTED, DefectState.RESOLVED)); }
    @Test void locationValidationWorks() { assertThrows(IllegalArgumentException.class, () -> LocationService.validate(new Location(null, "", "Назва", "Район"))); }
    @Test void defectValidationWorks() { assertThrows(IllegalArgumentException.class, () -> DefectService.validate(new Defect(null, 1L, "Опис", "REPORTED", 10.0, 25.0, 120.0, 0.0))); }
}