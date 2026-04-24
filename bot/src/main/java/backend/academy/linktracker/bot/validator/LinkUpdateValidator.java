package backend.academy.linktracker.bot.validator;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.entity.LogKey;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class LinkUpdateValidator {
    private final Validator validator;

    public void validate(LinkUpdate linkUpdate) {
        Set<ConstraintViolation<LinkUpdate>> constraintViolations = validator.validate(linkUpdate);

        if (!constraintViolations.isEmpty()) {
            log.atWarn()
                .setMessage("Ошибка валидации linkUpdate")
                .addKeyValue(LogKey.LINK_UPDATE, linkUpdate)
                .log();

            throw new IllegalArgumentException("Недопустимые входные параметры linkUpdate");
        }
    }
}
