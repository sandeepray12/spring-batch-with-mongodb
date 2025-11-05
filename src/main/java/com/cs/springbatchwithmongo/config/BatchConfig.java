package com.cs.springbatchwithmongo.config;

import com.cs.springbatchwithmongo.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.data.MongoCursorItemReader;
import org.springframework.batch.item.data.MongoItemWriter;
import org.springframework.batch.item.data.builder.MongoCursorItemReaderBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.item.file.transform.DelimitedLineAggregator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.Map;

@Configuration
@RequiredArgsConstructor
public class BatchConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager platformTransactionManager;
    private final MongoTemplate mongoTemplate;

    /**
     *  Mongo → CSV
     */
    @Bean
    public MongoCursorItemReader<User> mongoReader() {
        return new MongoCursorItemReaderBuilder<User>()
                .name("mongoToCsvReader")
                .template(mongoTemplate)
                .collection("user")
                .targetType(User.class)
                .sorts(Map.of("_id", Sort.Direction.DESC))
                .jsonQuery("{}")
                .build();
    }

    @Bean
    public FlatFileItemWriter<User> csvWriter() {
        return new FlatFileItemWriterBuilder<User>()
                .name("csvWriter")
                .resource(new FileSystemResource("users.csv"))
                .lineAggregator(new DelimitedLineAggregator<User>() {{
                    setDelimiter(",");
                    setFieldExtractor(user -> new Object[]{
                            user.getId(),
                            user.getFirstName(),
                            user.getLastName(),
                            user.getCity()
                    });
                }})
                .append(false)
                .build();
    }

    @Bean
    public Step exportStep() {
        return new StepBuilder("exportStep", jobRepository)
                .<User, User>chunk(50, platformTransactionManager)
                .reader(mongoReader())
                .writer(csvWriter())
                .build();
    }

    @Bean
    @Primary
    public Job exportJob() {
        return new JobBuilder("mongoToCsvJob", jobRepository)
                .start(exportStep())
                .build();
    }

    /**
     *  CSV → Mongo
     */
    @Bean
    public FlatFileItemReader<User> csvReader() {
        return new FlatFileItemReaderBuilder<User>()
                .name("csvToMongoReader")
                .resource(new ClassPathResource("user.csv"))
                .delimited()
                .names("firstName", "lastName", "city")
                .fieldSetMapper(new BeanWrapperFieldSetMapper<>() {{
                    setTargetType(User.class);
                }})
                .linesToSkip(1)
                .build();
    }

    @Bean
    public MongoItemWriter<User> mongoWriter() {
        MongoItemWriter<User> writer = new MongoItemWriter<>();
        writer.setTemplate(mongoTemplate);
        writer.setCollection("user");
        return writer;
    }

    @Bean
    public Step importStep() {
        return new StepBuilder("importStep", jobRepository)
                .<User, User>chunk(50, platformTransactionManager)
                .reader(csvReader())
                .writer(mongoWriter())
                .build();
    }

    @Bean
    //@Primary
    public Job importJob() {
        return new JobBuilder("csvToMongoJob", jobRepository)
                .start(importStep())
                .build();
    }
}
