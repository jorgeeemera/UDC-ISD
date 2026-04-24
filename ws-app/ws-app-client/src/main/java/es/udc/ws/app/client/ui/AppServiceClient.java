package es.udc.ws.app.client.ui;

import es.udc.ws.app.client.service.ClientSurveyServiceFactory;
import es.udc.ws.app.client.service.dto.ClientSurveyDto;

public class AppServiceClient {
    public static void main(String[] args) {

        if (args.length == 0) {
            printUsageAndExit();
        }

        try {
            switch (args[0]) {

                case "-a":
                    String question = args[1];
                    String endDate = args[2];

                    ClientSurveyDto dto = new ClientSurveyDto(question, endDate);
                    Long id = ClientSurveyServiceFactory.getService().addSurvey(dto);

                    System.out.println("Survey created with ID: " + id);
                    break;


                case "-f":
                    String keywords = args[1];
                    var surveys = ClientSurveyServiceFactory.getService().findSurveys(keywords);

                    if (surveys.isEmpty()) {
                        System.out.println("No surveys found.");
                    } else {
                        for (var s : surveys) {
                            System.out.println(s);
                        }
                    }
                    break;

                case "-g":
                    Long idToFind = Long.valueOf(args[1]);
                    var survey = ClientSurveyServiceFactory.getService().findSurvey(idToFind);
                    System.out.println(survey);
                    break;


                case "-r":
                    Long surveyId = Long.valueOf(args[1]);
                    String email = args[2];
                    boolean positive = Boolean.parseBoolean(args[3]);

                    Long answerId = ClientSurveyServiceFactory.getService()
                            .answerSurvey(surveyId, email, positive);

                    System.out.println("Answer created with ID: " + answerId);
                    break;

                case "-c":
                    Long surveyIdToCancel = Long.valueOf(args[1]);

                    ClientSurveyServiceFactory.getService().cancelSurvey(surveyIdToCancel);

                    System.out.println("Survey cancelled with ID: " + surveyIdToCancel);
                    break;

                case "-p":
                    Long surveyIdP = Long.valueOf(args[1]);
                    boolean onlyPositive = Boolean.parseBoolean(args[2]);

                    var answers = ClientSurveyServiceFactory.getService()
                            .findAnswers(surveyIdP, onlyPositive);

                    if (answers.isEmpty()) {
                        System.out.println("No answers found.");
                    } else {
                        for (var a : answers) {
                            System.out.println(a);
                        }
                    }
                    break;

                default:
                    printUsageAndExit();
            }

        } catch (Exception e) {
            System.err.println("Error: " + e.getClass().getSimpleName());
            System.err.println(e.getMessage());
        }
    }

    private static void printUsageAndExit() {
        System.err.println("Uso:");
        System.err.println("  -a <question> <endDate>");
        System.err.println("  -f <keywords>");
        System.err.println("  -g <surveyId>");
        System.err.println("  -r <surveyId> <email> <positive>");
        System.err.println("  -c <surveyId>");
        //System.err.println("  -p <surveyId> <onlyPositive>");
        System.exit(-1);
    }
}
