package com.example.SpringBatch.config;

import com.example.SpringBatch.entity.Person;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.data.RepositoryItemWriter;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.LineMapper;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.infrastructure.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.infrastructure.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineTokenizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.transaction.PlatformTransactionManager;
import com.example.SpringBatch.repository.PersonRepository;

@Configuration
public class SpringBatchConfg {

    private final PersonRepository personRepository;

    public SpringBatchConfg(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    /* Read the datat from text/CSV file.
    *  Means every row that read will eventually become a person object
    * */
    @Bean
    public FlatFileItemReader<Person> reader()
    {
        return new FlatFileItemReaderBuilder<Person>()
                .name("personItemReader")
                .resource(new ClassPathResource("people-1000.csv"))
                .linesToSkip(1)
                .lineMapper(lineMapper())  // convert each line into Person
                .targetType(Person.class)
                .build();

    }

    /*
    * DefaultLineMapper does two things:
    *
    * 1: Tokenizer: splits csv line into fields
    *
    * 2. FiledSetMapper: convert those fields into Person Object
    *
    * DelimitedLineTokenizer is responsible for splitting one csv line
    * for e.g:
    * 1,abc,harry
    *
    * becomes -->
    *
    * 1
    * abc
    * harry
    *
    * */

    @Bean
    public LineMapper<Person> lineMapper()
    {
        DefaultLineMapper<Person> lineMapper = new DefaultLineMapper<>();
        DelimitedLineTokenizer lineTokenizer = new DelimitedLineTokenizer();

        lineTokenizer.setDelimiter(",");
        lineTokenizer.setStrict(false); // Don't be extremely strict about the number of columns in every row
        lineTokenizer.setNames("index","userId","firstname","lastname","gender","email","phone","dateOfBirth","jobTitle");

        BeanWrapperFieldSetMapper<Person> fieldSetMapper = new BeanWrapperFieldSetMapper<>();
        fieldSetMapper.setTargetType(Person.class);
        lineMapper.setLineTokenizer(lineTokenizer);
        lineMapper.setFieldSetMapper(fieldSet ->{
            // create a person object manually
            Person person = new Person();

            person.setUserId(fieldSet.readString("userId"));
            person.setFirstName(fieldSet.readString("firstname"));
            person.setLastName(fieldSet.readString("lastname"));
            person.setGender(fieldSet.readString("gender"));
            person.setEmail(fieldSet.readString("email"));
            person.setPhone(fieldSet.readString("phone"));
            person.setDateOfBirth(fieldSet.readString("dateOfBirth"));
            person.setJobTitle(fieldSet.readString("jobTitle"));
            return person;
        });

        return lineMapper;
    }

    /* PersonProcessor process the data:
    *  like:
    *  -> validated data
    *  -> modify the data
    *  -> filter data
    *  -> transform data
    *
    * */
    @Bean
    PersonProcessor processor()
    {
        return new PersonProcessor();
    }


    /* RepositoryItemWriter --> user personRepository to save person object into database */
    @Bean
    public RepositoryItemWriter<Person> writer() {
        return new RepositoryItemWriter<>(
                personRepository
        );
    }

    // Step represent one stage of Batch Job
    @Bean
    public Step step(JobRepository jobRepository,
                     PlatformTransactionManager platformTransactionManager,
                     FlatFileItemReader<Person> reader,
                     PersonProcessor processor,
                     RepositoryItemWriter<Person> writer)
    {
        return new StepBuilder("csv-import-step", jobRepository)
                .<Person, Person>chunk(10)
                .transactionManager(platformTransactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .build();
    }


    @Bean
    public Job job(JobRepository jobRepository, Step step)
    {
        return new JobBuilder("importPersonsData",jobRepository)
                .start(step)
                .build();
    }
}
