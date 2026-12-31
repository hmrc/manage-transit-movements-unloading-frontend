/*
 * Copyright 2025 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package viewModels.houseConsignment.index

import base.{AppWithDefaultMockFixtures, SpecBase}
import generators.Generators
import models.{CheckMode, NormalMode}
import org.scalatestplus.scalacheck.ScalaCheckPropertyChecks
import viewModels.houseConsignment.index.UniqueConsignmentReferenceViewModel.UniqueConsignmentReferenceViewModelProvider

class UniqueConsignmentReferenceViewModelSpec
    extends SpecBase
    with AppWithDefaultMockFixtures
    with ScalaCheckPropertyChecks
    with Generators {

  "must create view model" - {
    "when NormalMode" in {
      val viewModelProvider = new UniqueConsignmentReferenceViewModelProvider()

      val result = viewModelProvider(NormalMode, houseConsignmentIndex)(messages)

      result.title mustBe s"What is the Unique Consignment Reference (UCR) for house consignment ${houseConsignmentIndex.display}?"
      result.heading mustBe s"What is the Unique Consignment Reference (UCR) for house consignment ${houseConsignmentIndex.display}?"
    }
  }

  "when CheckMode" in {
    val viewModelProvider = new UniqueConsignmentReferenceViewModelProvider()

    val result = viewModelProvider(CheckMode, houseConsignmentIndex)(messages)

    result.title mustBe s"What is the new Unique Consignment Reference (UCR) for house consignment ${houseConsignmentIndex.display}?"
    result.heading mustBe s"What is the new Unique Consignment Reference (UCR) for house consignment ${houseConsignmentIndex.display}?"
  }

}
