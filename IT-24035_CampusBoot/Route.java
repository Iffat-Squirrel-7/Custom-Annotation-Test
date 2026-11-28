import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Route {
    // The starter code uses @Route("/hello"), which requires an element named value().
    String value() default "";
    // The specification names the element path(); both forms are supported.
    String path() default "";
}
