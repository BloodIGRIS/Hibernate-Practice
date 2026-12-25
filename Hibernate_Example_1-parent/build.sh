#!/bin/bash

echo "build ..."
if [ "local_bundle_mock" = $1 ] ; then
    mvn clean package -pl Hibernate_Example_1-bundle-mock -am -Dbdmgc.skip=false -Dcodeg.author=fastjrun
elif [ "provider_mock" = $1 ] ; then
    mvn clean package -pl Hibernate_Example_1-provider-mock -am -Dbdmgc.skip=false -Dcodeg.author=fastjrun
    cp Hibernate_Example_1-provider-mock/target/Hibernate_Example_1-provider-mock.war ~/server/tomcat8/webapps/Hibernate_Example_1-provider-mock.war
elif [ "package_api_test" = $1 ] ; then
    mvn clean package -pl Hibernate_Example_1-api-test -am -Dclientgc.skip=false -Dcodeg.author=fastjrun
elif [ "unitTest" = $1 ] ; then
    mvn clean verify -pl Hibernate_Example_1-test -PunitTest -am
elif [ "mock_test" = $1 ] ; then
    mvn clean package -pl Hibernate_Example_1-api-test -Dclientgc.skip=false -Dcodeg.author=fastjrun -Pmock
elif [ "package_provider" = $1 ] ; then
    mvn clean package -pl Hibernate_Example_1-provider -am -Dbasegc.skip=false -Dbdgc.skip=false -Dcodeg.author=fastjrun -P$2
    cp Hibernate_Example_1-provider/target/Hibernate_Example_1-provider.war ~/server/tomcat8/webapps/Hibernate_Example_1-provider.war
elif [ "api_test" = $1 ] ; then
    mvn clean package -pl Hibernate_Example_1-api-test -Dclientgc.skip=false -Dcodeg.author=fastjrun -P$2
elif [ "package_task" = $1 ] ; then
    mvn clean package -pl Hibernate_Example_1-task -am -Dbasegc.skip=false -Dbdgc.skip=false -Dcodeg.author=fastjrun -P$2
    rm -rf ~/app/Hibernate_Example_1/Hibernate_Example_1-task
    cp -r Hibernate_Example_1-task/target/Hibernate_Example_1-task/Hibernate_Example_1-task ~/app/Hibernate_Example_1/Hibernate_Example_1-task
elif [ "package_ci" = $1 ] ; then
    mvn clean package -pl Hibernate_Example_1-base -am -Dbasegc.skip=false -Dcodeg.author=fastjrun
    mvn clean package -pl Hibernate_Example_1-bundle -am -Dbdgc.skip=false -Dcodeg.author=fastjrun
    mvn clean package -pl Hibernate_Example_1-api-test -am -Dclientgc.skip=false -Dcodeg.author=fastjrun -Dmaven.test.skip=true
    mvn clean package -pl Hibernate_Example_1-bundle-mock -am -Dbdmgc.skip=false -Dcodeg.author=fastjrun
    mvn clean package -pl Hibernate_Example_1-api -am -Dapigc.skip=false -Dcodeg.author=fastjrun
elif [ "service_ut" = $1 ] ; then
    mvn clean package -pl Hibernate_Example_1-test -am -Dbasegc.skip=false -Dbdgc.skip=false -Dcodeg.author=fastjrun -P$2
fi
echo "build done."