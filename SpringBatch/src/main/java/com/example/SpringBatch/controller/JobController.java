package com.example.SpringBatch.controller;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/jobs")
public class JobController {

    private final JobOperator jobOperator;
    private final Job job;

    public JobController(JobOperator jobOperator , Job job)
    {
        this.job = job;
        this.jobOperator = jobOperator;
    }

    @PostMapping("/importData")
    public String launchJob()
    {
        JobParameters jobParameter = new JobParametersBuilder()
                .addLong("startAt", System.currentTimeMillis())
                .toJobParameters();

        try
        {
            JobExecution jobExecution = jobOperator.start(job, jobParameter);

            return jobExecution.getStatus().toString();
        }
        catch (Exception ex)
        {
            ex.printStackTrace();
            return "Job failed with exception" + ex.getMessage();
        }
    }




}
