CREATE TABLE course_labels (
    course_id UUID NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    label VARCHAR(32) NOT NULL,
    PRIMARY KEY (course_id, label)
);

CREATE TABLE blog_post_labels (
    blog_post_id UUID NOT NULL REFERENCES blog_posts(id) ON DELETE CASCADE,
    label VARCHAR(32) NOT NULL,
    PRIMARY KEY (blog_post_id, label)
);
