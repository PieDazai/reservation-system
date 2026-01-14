package work.ivanov.reservation;

import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class AopConf {

    Logger logger = LoggerFactory.getLogger(AopConf.class);

    @Pointcut("within(work.ivanov.reservation.reservations.ReservationService+)")
    public void anyServiceMethod() {}

    @Pointcut("args(Long)")
    public void anyServiceMethodTest() {}

    @Before("anyServiceMethod() && args(Long)")
    public void beforeServiceMethod() {
        logger.info("===== Before Service Method =====");
    }

    @After("anyServiceMethod() && args(Long)")
    public void afterServiceMethod() {
        logger.info("===== After Service Method =====");
    }

    @AfterReturning("anyServiceMethod() && args(Long)")
    public void afterReturningServiceMethod() {
        logger.info("===== After Returning Service Method =====");
    }
}
