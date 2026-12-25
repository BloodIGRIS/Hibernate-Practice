#!/bin/bash

echo "clean ..."
# rm Hibernate_Example_1-api
rm -rf Hibernate_Example_1-api/src/

# rm Hibernate_Example_1-api-test
rm -rf Hibernate_Example_1-api-test/src/main/
rm -rf Hibernate_Example_1-api-test/src/test/java/
rm -rf Hibernate_Example_1-api-test/src/test/resources/testng.xml
rm -rf Hibernate_Example_1-api-test/src/test/data/

# rm Hibernate_Example_1-base
rm -rf Hibernate_Example_1-base/src/

# rm Hibernate_Example_1-api
rm -rf Hibernate_Example_1-api/src/

# rm Hibernate_Example_1-bundle
rm -rf Hibernate_Example_1-bundle/src/

# rm Hibernate_Example_1-bundle-mock
rm -rf Hibernate_Example_1-bundle-mock/src/

mvn clean
echo "clean done."