package tutorapplication.mapper;

import tutorapplication.bean.LessonBean;
import tutorapplication.model.Lesson;
import tutorapplication.model.Tutor;

public final class LessonMapper {

    private LessonMapper() {}

    public static LessonBean toBean(Lesson lesson) {
        if (lesson == null)
            return null;

        LessonBean bean = new LessonBean();
        bean.setSubject(lesson.getSubject());
        bean.setDay(lesson.getDate());
        bean.setTimeSlot(lesson.getTime());
        bean.setMaxPrice(lesson.getPrice());
        bean.setAvailable(lesson.isAvailable());
        if (lesson.getTutor() != null) {
            bean.setTutorEmail(lesson.getTutor().getEmail());
        }
        return bean;
    }

    public static Lesson toModel(LessonBean bean, Tutor tutor) {
        if (bean == null || tutor == null) return null;
        return tutor.createLesson(
                bean.getSubject(),
                bean.getDay(),
                bean.getTimeSlot(),
                bean.getMaxPrice()
        );
    }
}