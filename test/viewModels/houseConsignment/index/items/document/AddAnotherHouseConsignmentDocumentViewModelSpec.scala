/*
 * Copyright 2024 HM Revenue & Customs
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

package viewModels.houseConsignment.index.items.document

import base.{AppWithDefaultMockFixtures, SpecBase}
import generators.Generators
import models.DocType.{Previous, Support, Transport}
import models.reference.DocumentType
import models.{CheckMode, Index, Mode, NormalMode}
import org.scalacheck.Arbitrary.arbitrary
import org.scalatestplus.scalacheck.ScalaCheckPropertyChecks
import pages.houseConsignment.index.items.document.{DocumentReferenceNumberPage, TypePage}
import pages.sections.houseConsignment.index.items.documents.DocumentSection
import viewModels.ListItem
import viewModels.houseConsignment.index.items.document.AddAnotherHouseConsignmentDocumentViewModel.AddAnotherHouseConsignmentDocumentViewModelProvider

class AddAnotherHouseConsignmentDocumentViewModelSpec
    extends SpecBase
    with AppWithDefaultMockFixtures
    with ScalaCheckPropertyChecks
    with Generators {

  "must create view model" - {
    "when Normal mode" in {
      val houseConsignmentMode = arbitrary[Mode].sample.value
      val itemMode             = NormalMode
      val viewModelProvider    = new AddAnotherHouseConsignmentDocumentViewModelProvider()
      val userAnswers          = emptyUserAnswers
      val result: AddAnotherHouseConsignmentDocumentViewModel =
        viewModelProvider.apply(
          userAnswers,
          arrivalId,
          houseConsignmentIndex,
          itemIndex,
          houseConsignmentMode,
          itemMode
        )

      result.title(
        itemIndex,
        houseConsignmentIndex
      ) mustEqual "You have added 0 documents to item 1 in house consignment 1"
      result.heading(
        itemIndex,
        houseConsignmentIndex
      ) mustEqual "You have added 0 documents to item 1 in house consignment 1"

      result
    }

    "when Check mode" in {
      val houseConsignmentMode = CheckMode
      val itemMode             = CheckMode
      val viewModelProvider    = new AddAnotherHouseConsignmentDocumentViewModelProvider()
      val userAnswers          = emptyUserAnswers
      val result = viewModelProvider.apply(
        userAnswers,
        arrivalId,
        houseConsignmentIndex,
        itemIndex,
        houseConsignmentMode,
        itemMode
      )

      result.title(
        itemIndex,
        houseConsignmentIndex
      ) mustEqual "You have added 0 documents to item 1 in house consignment 1"
      result.heading(
        itemIndex,
        houseConsignmentIndex
      ) mustEqual "You have added 0 documents to item 1 in house consignment 1"
    }

    "list items" - {

      "when empty user answers" - {
        "must return empty list of list items" in
          forAll(arbitrary[Mode]) { mode =>
            val userAnswers = emptyUserAnswers

            val result = new AddAnotherHouseConsignmentDocumentViewModelProvider().apply(
              userAnswers,
              arrivalId,
              houseConsignmentIndex,
              itemIndex,
              mode,
              mode
            )
            result.listItems mustEqual Nil
            result.title(
              itemIndex,
              houseConsignmentIndex
            ) mustEqual "You have added 0 documents to item 1 in house consignment 1"
            result.heading(
              itemIndex,
              houseConsignmentIndex
            ) mustEqual "You have added 0 documents to item 1 in house consignment 1"
            result.legend(
              itemIndex,
              houseConsignmentIndex
            ) mustEqual "Do you want to add a document to item 1 in house consignment 1?"
            result.maxLimitLabel(itemIndex, houseConsignmentIndex) mustEqual
              "You cannot add any more documents to item 1 in house consignment 1. To add another, you need to remove one first."
            result.maxLimitLabelForType(itemIndex, houseConsignmentIndex) must not be defined
            result.nextIndex mustEqual Index(0)
          }
      }

      "must get list items" - {

        "when there is one document" in
          forAll(arbitrary[Mode]) { mode =>
            val userAnswers = emptyUserAnswers
              .setValue(TypePage(Index(0), Index(0), Index(0)), DocumentType(Support, "code1", "description1"))
              .setValue(DocumentReferenceNumberPage(Index(0), Index(0), Index(0)), "ref1")

            val result = new AddAnotherHouseConsignmentDocumentViewModelProvider().apply(
              userAnswers,
              arrivalId,
              houseConsignmentIndex,
              itemIndex,
              mode,
              mode
            )

            result.listItems.length mustEqual 1
            result.listItems.head.name mustEqual "Supporting - (code1) description1 - ref1"
            result.title(
              itemIndex,
              houseConsignmentIndex
            ) mustEqual "You have added 1 document to item 1 in house consignment 1"
            result.heading(
              itemIndex,
              houseConsignmentIndex
            ) mustEqual "You have added 1 document to item 1 in house consignment 1"
            result.legend(
              itemIndex,
              houseConsignmentIndex
            ) mustEqual "Do you want to add another document to item 1 in house consignment 1?"
            result.maxLimitLabel(itemIndex, houseConsignmentIndex) mustEqual
              "You cannot add any more documents to item 1 in house consignment 1. To add another, you need to remove one first."
            result.nextIndex mustEqual Index(1)
          }

        "when transport documents reached max limit" in
          forAll(arbitrary[Mode]) { mode =>
            val maxDocLimit  = frontendAppConfig.maxTransportDocumentsConsignment
            val transportDoc = arbitrary[DocumentType](arbitraryTransportDocument).sample.value
            val maxTransportDocs = (0 until maxDocLimit).foldLeft(emptyUserAnswers) { (answers, index) =>
              answers.setValue(TypePage(Index(0), Index(0), Index(index)), transportDoc)
            }
            val userAnswers = maxTransportDocs

            val result = new AddAnotherHouseConsignmentDocumentViewModelProvider().apply(
              userAnswers,
              arrivalId,
              houseConsignmentIndex,
              itemIndex,
              mode,
              mode
            )

            result.maxLimitLabelForType(itemIndex, houseConsignmentIndex).get mustEqual
              "You cannot add any more transport documents to item 1 in house consignment 1. To add another, you need to remove one first. You can, however, still add a supporting document to your item."
            result.allowMore mustEqual true
          }

        "when supporting documents reached max limit" in
          forAll(arbitrary[Mode]) { mode =>
            val maxDocLimit = frontendAppConfig.maxSupportingDocumentsConsignment
            val supportDoc  = arbitrary[DocumentType](arbitrarySupportDocument).sample.value
            val maxSupportDocs = (0 until maxDocLimit).foldLeft(emptyUserAnswers) { (answers, index) =>
              answers.setValue(TypePage(Index(0), Index(0), Index(index)), supportDoc)
            }
            val userAnswers = maxSupportDocs

            val result = new AddAnotherHouseConsignmentDocumentViewModelProvider().apply(
              userAnswers,
              arrivalId,
              houseConsignmentIndex,
              itemIndex,
              mode,
              mode
            )

            result.maxLimitLabelForType(itemIndex, houseConsignmentIndex).get mustEqual
              "You cannot add any more supporting documents to item 1 in house consignment 1. To add another, you need to remove one first. You can, however, still add a transport document to your item."
            result.allowMore mustEqual true
          }

        "when all documents reached max limit" in
          forAll(arbitrary[Mode]) { mode =>
            val maxDocLimit =
              frontendAppConfig.maxSupportingDocumentsConsignment + frontendAppConfig.maxTransportDocumentsConsignment
            val supportDoc   = arbitrary[DocumentType](arbitrarySupportDocument).sample.value
            val transportDoc = arbitrary[DocumentType](arbitraryTransportDocument).sample.value

            val maxSupportDocs = (0 until maxDocLimit).foldLeft(emptyUserAnswers) { (answers, index) =>
              answers.setValue(TypePage(Index(0), Index(0), Index(index)), supportDoc)
            }

            val maxDocs = (maxDocLimit until maxDocLimit * 2).foldLeft(maxSupportDocs) { (answers, index) =>
              answers.setValue(TypePage(Index(0), Index(0), Index(index)), transportDoc)
            }
            val userAnswers = maxDocs

            val result = new AddAnotherHouseConsignmentDocumentViewModelProvider().apply(
              userAnswers,
              arrivalId,
              houseConsignmentIndex,
              itemIndex,
              mode,
              mode
            )

            result.allowMore mustEqual false
          }

        "when there are multiple documents" in
          forAll(arbitrary[Mode]) { mode =>
            val userAnswers = emptyUserAnswers
              .setValue(TypePage(Index(0), Index(0), Index(0)), DocumentType(Support, "code1", "description1"))
              .setValue(DocumentReferenceNumberPage(Index(0), Index(0), Index(0)), "ref1")
              .setValue(TypePage(Index(0), Index(0), Index(1)), DocumentType(Transport, "code2", "description2"))
              .setValue(DocumentReferenceNumberPage(Index(0), Index(0), Index(1)), "ref2")

            val result = new AddAnotherHouseConsignmentDocumentViewModelProvider().apply(
              userAnswers,
              arrivalId,
              houseConsignmentIndex,
              itemIndex,
              mode,
              mode
            )
            result.listItems.length mustEqual 2
            result.listItems.head.name mustEqual "Supporting - (code1) description1 - ref1"
            result.listItems.last.name mustEqual "Transport - (code2) description2 - ref2"
            result.title(
              itemIndex,
              houseConsignmentIndex
            ) mustEqual "You have added 2 documents to item 1 in house consignment 1"
            result.heading(
              itemIndex,
              houseConsignmentIndex
            ) mustEqual "You have added 2 documents to item 1 in house consignment 1"
            result.legend(
              itemIndex,
              houseConsignmentIndex
            ) mustEqual "Do you want to add another document to item 1 in house consignment 1?"
            result.maxLimitLabel(itemIndex, houseConsignmentIndex) mustEqual
              "You cannot add any more documents to item 1 in house consignment 1. To add another, you need to remove one first."

            result.nextIndex mustEqual Index(2)
          }

        "ignores previous document type" in
          forAll(arbitrary[Mode]) { mode =>
            val userAnswers = emptyUserAnswers
              .setValue(TypePage(Index(0), Index(0), Index(0)), DocumentType(Previous, "code1", "description1"))
              .setValue(DocumentReferenceNumberPage(Index(0), Index(0), Index(0)), "ref1")

            val result = new AddAnotherHouseConsignmentDocumentViewModelProvider().apply(
              userAnswers,
              arrivalId,
              houseConsignmentIndex,
              itemIndex,
              mode,
              mode
            )

            result.listItems mustEqual Nil
            result.title(
              itemIndex,
              houseConsignmentIndex
            ) mustEqual "You have added 0 documents to item 1 in house consignment 1"
            result.heading(
              itemIndex,
              houseConsignmentIndex
            ) mustEqual "You have added 0 documents to item 1 in house consignment 1"
            result.legend(
              itemIndex,
              houseConsignmentIndex
            ) mustEqual "Do you want to add a document to item 1 in house consignment 1?"
            result.maxLimitLabel(itemIndex, houseConsignmentIndex) mustEqual
              "You cannot add any more documents to item 1 in house consignment 1. To add another, you need to remove one first."
            result.nextIndex mustEqual Index(1)
          }

        "when one has been removed" in
          forAll(arbitrary[Mode]) { mode =>
            val userAnswers = emptyUserAnswers
              .setValue(TypePage(Index(0), Index(0), Index(0)), DocumentType(Support, "code1", "description1"))
              .setValue(DocumentReferenceNumberPage(Index(0), Index(0), Index(0)), "ref1")
              .setRemoved(DocumentSection(Index(0), Index(0), Index(1)))
              .setValue(TypePage(Index(0), Index(0), Index(2)), DocumentType(Transport, "code2", "description2"))
              .setValue(DocumentReferenceNumberPage(Index(0), Index(0), Index(2)), "ref2")

            val result = new AddAnotherHouseConsignmentDocumentViewModelProvider().apply(
              userAnswers,
              arrivalId,
              houseConsignmentIndex,
              itemIndex,
              mode,
              mode
            )
            result.listItems.length mustEqual 2
            result.title(
              itemIndex,
              houseConsignmentIndex
            ) mustEqual "You have added 2 documents to item 1 in house consignment 1"
            result.heading(
              itemIndex,
              houseConsignmentIndex
            ) mustEqual "You have added 2 documents to item 1 in house consignment 1"
            result.legend(
              itemIndex,
              houseConsignmentIndex
            ) mustEqual "Do you want to add another document to item 1 in house consignment 1?"
            result.maxLimitLabel(itemIndex, houseConsignmentIndex) mustEqual
              "You cannot add any more documents to item 1 in house consignment 1. To add another, you need to remove one first."
            result.nextIndex mustEqual Index(3) // take 'removed item' into account when calculating the next index
          }

        "and show change and remove links" in
          forAll(arbitrary[Mode]) { mode =>
            val userAnswers = emptyUserAnswers
              .setValue(TypePage(Index(0), Index(0), Index(0)), DocumentType(Support, "code1", "description1"))
              .setValue(DocumentReferenceNumberPage(Index(0), Index(0), Index(0)), "ref1")
              .setValue(TypePage(Index(0), Index(0), Index(1)), DocumentType(Transport, "code2", "description2"))
              .setValue(DocumentReferenceNumberPage(Index(0), Index(0), Index(1)), "ref2")

            val result = new AddAnotherHouseConsignmentDocumentViewModelProvider().apply(
              userAnswers,
              arrivalId,
              houseConsignmentIndex,
              itemIndex,
              mode,
              mode
            )

            result.listItems mustEqual Seq(
              ListItem(
                name = "Supporting - (code1) description1 - ref1",
                changeUrl = None,
                removeUrl = Some(
                  controllers.houseConsignment.index.items.document.routes.RemoveDocumentYesNoController
                    .onPageLoad(arrivalId, mode, mode, Index(0), Index(0), Index(0))
                    .url
                )
              ),
              ListItem(
                name = "Transport - (code2) description2 - ref2",
                changeUrl = None,
                removeUrl = Some(
                  controllers.houseConsignment.index.items.document.routes.RemoveDocumentYesNoController
                    .onPageLoad(arrivalId, mode, mode, Index(0), Index(0), Index(1))
                    .url
                )
              )
            )

            result.nextIndex mustEqual Index(2)
          }
      }
    }
  }

}
