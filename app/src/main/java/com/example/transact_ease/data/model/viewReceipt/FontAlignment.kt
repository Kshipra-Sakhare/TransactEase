//package com.example.transact_ease.data.model.viewReceipt
//
//object FontAlignment {
//    /**
//     * Aligns text to center for size 1 font
//     * @param text Text to be centered
//     * @return Centered text with proper spacing
//     */
//    fun alignCenterSize1(text: String?): String {
//        if (text == null || text.isEmpty()) {
//            return ""
//        }
//
//
//        // Assuming 42 characters per line for size 1
//        val lineWidth = 42
//        val textLength = text.length
//
//        if (textLength >= lineWidth) {
//            return text
//        }
//
//        val spacesNeeded = lineWidth - textLength
//        val leftSpaces = spacesNeeded / 2
//
//        val builder = StringBuilder()
//        for (i in 0..<leftSpaces) {
//            builder.append(" ")
//        }
//
//        builder.append(text)
//        return builder.toString()
//    }
//
//    /**
//     * Aligns text to center for size 2 font
//     * @param text Text to be centered
//     * @return Centered text with proper spacing
//     */
//    fun alignCenterSize2(text: String?): String {
//        if (text == null || text.isEmpty()) {
//            return ""
//        }
//
//
//        // Assuming 32 characters per line for size 2
//        val lineWidth = 32
//        val textLength = text.length
//
//        if (textLength >= lineWidth) {
//            return text
//        }
//
//        val spacesNeeded = lineWidth - textLength
//        val leftSpaces = spacesNeeded / 2
//
//        val builder = StringBuilder()
//        for (i in 0..<leftSpaces) {
//            builder.append(" ")
//        }
//
//        builder.append(text)
//        return builder.toString()
//    }
//
//    /**
//     * Creates a left-right aligned text (for labels and values)
//     * @param leftText Text to be aligned to the left
//     * @param rightText Text to be aligned to the right
//     * @return Left and right aligned text with proper spacing
//     */
//    fun leftRightAlignment(leftText: String?, rightText: String?): String {
//        var leftText = leftText
//        var rightText = rightText
//        if (leftText == null) leftText = ""
//        if (rightText == null) rightText = ""
//
//
//        // Assuming 42 characters per line for size 1
//        val lineWidth = 42
//        var leftLength = leftText.length
//        var rightLength = rightText.length
//
//
//        // Ensure we don't exceed the line width
//        if (leftLength + rightLength + 1 > lineWidth) {
//            // If combined length is too long, truncate the right text
//            if (leftLength > lineWidth / 2) {
//                leftText = leftText.substring(0, lineWidth / 2 - 2) + ".."
//                leftLength = leftText.length
//            }
//
//            val maxRightLength = lineWidth - leftLength - 1
//            if (rightLength > maxRightLength) {
//                rightText = rightText.substring(0, maxRightLength - 2) + ".."
//                rightLength = rightText.length
//            }
//        }
//
//        val spacesNeeded = lineWidth - leftLength - rightLength
//
//        val builder = StringBuilder()
//        builder.append(leftText)
//
//        for (i in 0..<spacesNeeded) {
//            builder.append(" ")
//        }
//
//        builder.append(rightText)
//        return builder.toString()
//    }
//}



package com.example.transact_ease.data.model.viewReceipt

object FontAlignment {
    fun alignCenterSize1(data: String): String {
        var data = data
        val data_length = data.length
        data = if ((data_length == 1) || (data_length == 2)) {
            "                  $data"
        } else if ((data_length == 3) || (data_length == 4)) {
            "                 $data"
        } else if ((data_length == 5) || (data_length == 6)) {
            "                $data"
        } else if ((data_length == 7) || (data_length == 8)) {
            "               $data"
        } else if ((data_length == 9) || (data_length == 10)) {
            "              $data"
        } else if ((data_length == 11) || (data_length == 12)) {
            "             $data"
        } else if ((data_length == 13) || (data_length == 14)) {
            "            $data"
        } else if ((data_length == 15) || (data_length == 16)) {
            "           $data"
        } else if ((data_length == 17) || (data_length == 18)) {
            "          $data"
        } else if ((data_length == 19) || (data_length == 20)) {
            "         $data"
        } else if ((data_length == 21) || (data_length == 22)) {
            "        $data"
        } else if ((data_length == 23) || (data_length == 24)) {
            "       $data"
        } else if ((data_length == 25) || (data_length == 26)) {
            "      $data"
        } else if ((data_length == 27) || (data_length == 28)) {
            "     $data"
        } else if ((data_length == 29) || (data_length == 30)) {
            "    $data"
        } else if ((data_length == 31) || (data_length == 32)) {
            "   $data"
        } else if ((data_length == 33) || (data_length == 34)) {
            "  $data"
        } else if ((data_length == 35) || (data_length == 36)) {
            " $data"
        } else if ((data_length == 37) || (data_length == 38)) {
            "" + data
        } else {
            data
        }
        return data
    }

    fun alignCenterSize2(data: String): String {
        var data = data
        val data_length = data.length
        data = if (data_length == 1) {
            "              $data" //14
        } else if ((data_length == 2) || data_length == 3) {
            "             $data" //13
        } else if ((data_length == 4) || (data_length == 5)) {
            "            $data" //12
        } else if ((data_length == 6) || (data_length == 7)) {
            "           $data" //11
        } else if ((data_length == 8) || (data_length == 9)) {
            "          $data" //10
        } else if ((data_length == 10) || (data_length == 11)) {
            "         $data" //9
        } else if ((data_length == 12) || (data_length == 13)) {
            "        $data" //8
        } else if ((data_length == 14) || (data_length == 15)) {
            "       $data" //7
        } else if ((data_length == 16) || (data_length == 17)) {
            "      $data" //6
        } else if ((data_length == 18) || (data_length == 19)) {
            "     $data" //5
        } else if ((data_length == 20) || (data_length == 21)) {
            "    $data" //4
        } else if ((data_length == 22) || (data_length == 23)) {
            "   $data" //3
        } else if ((data_length == 24) || (data_length == 25)) {
            "  $data" //2
        } else if ((data_length == 26) || (data_length == 27)) {
            " $data" //1
        } else {
            data
        }
        return data
    }

    fun alignCenterSize3(data: String): String {
        var data = data
        val data_length = data.length
        data = if ((data_length == 1) || (data_length == 2)) {
            "          $data" //10
        } else if (data_length == 3 || data_length == 4) {
            "         $data" //9
        } else if (data_length == 5 || data_length == 6) {
            "        $data"
        } else if (data_length == 7 || data_length == 8) {
            "       $data"
        } else if (data_length == 9 || data_length == 10) {
            "      $data"
        } else if (data_length == 11 || data_length == 12) {
            "     $data"
        } else if (data_length == 13 || data_length == 14) {
            "    $data"
        } else if (data_length == 15 || data_length == 16) {
            "   $data"
        } else if (data_length == 17 || data_length == 18) {
            "  $data"
        } else if (data_length == 19 || data_length == 20) {
            " $data"
        } else {
            data
        }
        return data
    }

    fun alignRightSize2T(data: String): String {
        var data = data
        val data_length = data.length
        data = if (data.length == 1) {
            "                  $data" //18
        } else if (data.length == 2) {
            "                 $data" //17
        } else if (data.length == 3) {
            "                $data" //16
        } else if (data.length == 4) {
            "              $data" //15
        } else if (data.length == 5) {
            "             $data" //14
        } else if (data.length == 6) {
            "            $data" //13
        } else if (data.length == 7) {
            "           $data" //12
        } else if (data.length == 8) {
            "           $data" //11
        } else if (data.length == 9) {
            "          $data" //10
        } else if (data.length == 10) {
            "         $data" //9
        } else if (data.length == 11) {
            "        $data" //8
        } else if (data.length == 12) {
            "       $data" //7
        } else {
            "      $data"
        }
        return data
    }

    fun alignRightSize2(data: String): String {
        var data = data
        val data_length = data.length
        data = if (data.length == 1) {
            "                  $data" //18
        } else if (data.length == 2) {
            "                 $data" //17
        } else if (data.length == 3) {
            "                $data" //16
        } else if (data.length == 4) {
            "              $data" //15
        } else if (data.length == 5) {
            "             $data" //14
        } else if (data.length == 6) {
            "             $data" //13
        } else if (data.length == 7) {
            "            $data" //12
        } else if (data.length == 8) {
            "           $data" //11
        } else if (data.length == 9) {
            "          $data" //10
        } else if (data.length == 10) {
            "         $data" //9
        } else if (data.length == 11) {
            "        $data" //8
        } else if (data.length == 12) {
            "       $data" //7
        } else {
            "      $data"
        }
        return data
    }

    fun alignRightSize222(data: String): String {
        var data = data
        val data_length = data.length

        data = if (data.length == 1) {
            "                 $data" //18
        } else if (data.length == 2) {
            "                $data" //17
        } else if (data.length == 3) {
            "               $data" //16
        } else if (data.length == 4) {
            "             $data" //15
        } else if (data.length == 5) {
            "            $data" //14
        } else if (data.length == 6) {
            "            $data" //13
        } else if (data.length == 7) {
            "           $data" //12
        } else if (data.length == 8) {
            "          $data" //11
        } else if (data.length == 9) {
            "         $data" //10
        } else if (data.length == 10) {
            "        $data" //9
        } else if (data.length == 11) {
            "       $data" //8
        } else if (data.length == 12) {
            "      $data" //7
        } else {
            "     $data"
        }

        return data
    }

    fun alignRightSize22(data: String): String {
        var data = data
        val data_length = data.length

        data = if (data.length == 1) {
            "                  $data" //18
        } else if (data.length == 2) {
            "                 $data" //17
        } else if (data.length == 3) {
            "                $data" //16
        } else if (data.length == 4) {
            "               $data" //15
        } else if (data.length == 5) {
            "              $data" //14
        } else if (data.length == 6) {
            "             $data" //13
        } else if (data.length == 7) {
            "            $data" //12
        } else if (data.length == 8) {
            "           $data" //11
        } else if (data.length == 9) {
            "          $data" //10
        } else if (data.length == 10) {
            "         $data" //9
        } else if (data.length == 11) {
            "        $data" //8
        } else if (data.length == 12) {
            "       $data" //7
        } else {
            "      $data"
        }

        return data
    }

    fun alignRightSizeemi(data: String): String {
        var data = data
        val data_length = data.length

        data = if (data.length == 1) {
            "               $data" //18
        } else if (data.length == 2) {
            "              $data" //17
        } else if (data.length == 3) {
            "             $data" //16
        } else if (data.length == 4) {
            "            $data" //15
        } else if (data.length == 5) {
            "           $data" //14
        } else if (data.length == 6) {
            "          $data" //13
        } else if (data.length == 7) {
            "         $data" //12
        } else if (data.length == 8) {
            "        $data" //11
        } else if (data.length == 9) {
            "       $data" //10
        } else if (data.length == 10) {
            "      $data" //9
        } else if (data.length == 11) {
            "     $data" //8
        } else if (data.length == 12) {
            "    $data" //7
        } else {
            "   $data"
        }

        return data
    }

    fun alignRightSizedgereward(data: String): String {
        var data = data
        val data_length = data.length

        data = if (data.length == 1) {
            "             $data" //18
        } else if (data.length == 2) {
            "            $data" //17
        } else if (data.length == 3) {
            "           $data" //16
        } else if (data.length == 4) {
            "          $data" //15
        } else if (data.length == 5) {
            "         $data" //14
        } else if (data.length == 6) {
            "        $data" //13
        } else if (data.length == 7) {
            "       $data" //12
        } else if (data.length == 8) {
            "      $data" //11
        } else if (data.length == 9) {
            "     $data" //10
        } else if (data.length == 10) {
            "    $data" //9
        } else if (data.length == 11) {
            "   $data" //8
        } else if (data.length == 12) {
            "  $data" //7
        } else {
            " $data"
        }

        return data
    }

    fun leftRightAlignment(leftValue: String, rightValue: String): String {
        var data: String? = null
        val left_length = leftValue.length
        val right_length = rightValue.length

        when (left_length) {

            3 -> data = when (right_length) {
                1 -> "$leftValue                                  $rightValue" //34
                2 -> "$leftValue                                 $rightValue" //33
                3 -> "$leftValue                                $rightValue" //32
                4 -> "$leftValue                               $rightValue" //31
                5 -> "$leftValue                              $rightValue" //30
                6 -> "$leftValue                             $rightValue" //29
                7 -> "$leftValue                            $rightValue" //28
                8 -> "$leftValue                           $rightValue" //27
                9 -> "$leftValue                          $rightValue" //26
                10 -> "$leftValue                         $rightValue" //25
                11 -> "$leftValue                        $rightValue" //24
                12 -> "$leftValue                       $rightValue" //23
                13 -> "$leftValue                      $rightValue" //22
                14 -> "$leftValue                     $rightValue" //21
                15 -> "$leftValue                    $rightValue" //20
                16 -> "$leftValue                   $rightValue" //19
                17 -> "$leftValue                  $rightValue" //18
                18 -> "$leftValue                 $rightValue" //17
                19 -> "$leftValue                $rightValue" //16
                20 -> "$leftValue               $rightValue" //15
                else -> "$leftValue      $rightValue"
            }

            4 -> data = when (right_length) {
                1 -> "$leftValue                                 $rightValue" //33
                2 -> "$leftValue                                $rightValue" //32
                3 -> "$leftValue                               $rightValue" //31
                4 -> "$leftValue                              $rightValue" //30
                5 -> "$leftValue                             $rightValue" //29
                6 -> "$leftValue                            $rightValue" //28
                7 -> "$leftValue                           $rightValue" //27
                8 -> "$leftValue                          $rightValue" //26
                9 -> "$leftValue                         $rightValue" //25
                10 -> "$leftValue                        $rightValue" //24
                11 -> "$leftValue                       $rightValue" //23
                12 -> "$leftValue                      $rightValue" //22
                13 -> "$leftValue                     $rightValue" //21
                14 -> "$leftValue                    $rightValue" //20
                15 -> "$leftValue                   $rightValue" //19
                16 -> "$leftValue                  $rightValue" //18
                17 -> "$leftValue                 $rightValue" //17
                18 -> "$leftValue                $rightValue" //16
                19 -> "$leftValue               $rightValue" //15
                20 -> "$leftValue              $rightValue" //14
                else -> "$leftValue     $rightValue"
            }

            5 -> data = when (right_length) {
                1 -> "$leftValue                                $rightValue" //32
                2 -> "$leftValue                               $rightValue" //31
                3 -> "$leftValue                              $rightValue" //30
                4 -> "$leftValue                             $rightValue" //29
                5 -> "$leftValue                            $rightValue" //28
                6 -> "$leftValue                           $rightValue" //27
                7 -> "$leftValue                          $rightValue" //26
                8 -> "$leftValue                         $rightValue" //25
                9 -> "$leftValue                        $rightValue" //24
                10 -> "$leftValue                       $rightValue" //23
                11 -> "$leftValue                      $rightValue" //22
                12 -> "$leftValue                     $rightValue" //21
                13 -> "$leftValue                    $rightValue" //20
                14 -> "$leftValue                   $rightValue" //19
                15 -> "$leftValue                  $rightValue" //18
                16 -> "$leftValue                 $rightValue" //17
                17 -> "$leftValue                $rightValue" //16
                18 -> "$leftValue               $rightValue" //15
                19 -> "$leftValue              $rightValue" //14
                20 -> "$leftValue             $rightValue" //13
                else -> "$leftValue     $rightValue"
            }

            6 -> data = when (right_length) {
                1 -> "$leftValue                               $rightValue" //31
                2 -> "$leftValue                              $rightValue" //30
                3 -> "$leftValue                             $rightValue" //29
                4 -> "$leftValue                            $rightValue" //28
                5 -> "$leftValue                           $rightValue" //27
                6 -> "$leftValue                          $rightValue" //26
                7 -> "$leftValue                         $rightValue" //25
                8 -> "$leftValue                        $rightValue" //24
                9 -> "$leftValue                       $rightValue" //23
                10 -> "$leftValue                      $rightValue" //22
                11 -> "$leftValue                     $rightValue" //21
                12 -> "$leftValue                    $rightValue" //20
                13 -> "$leftValue                   $rightValue" //19
                14 -> "$leftValue                  $rightValue" //18
                15 -> "$leftValue                 $rightValue" //17
                16 -> "$leftValue                $rightValue" //16
                17 -> "$leftValue               $rightValue" //15
                18 -> "$leftValue              $rightValue" //14
                19 -> "$leftValue             $rightValue" //13
                20 -> "$leftValue            $rightValue" //12
                else -> "$leftValue     $rightValue"
            }

            7 -> data = when (right_length) {
                1 -> "$leftValue                              $rightValue" //30
                2 -> "$leftValue                             $rightValue" //29
                3 -> "$leftValue                            $rightValue" //28
                4 -> "$leftValue                           $rightValue" //27
                5 -> "$leftValue                          $rightValue" //26
                6 -> "$leftValue                         $rightValue" //25
                7 -> "$leftValue                        $rightValue" //24
                8 -> "$leftValue                       $rightValue" //23
                9 -> "$leftValue                      $rightValue" //22
                10 -> "$leftValue                     $rightValue" //21
                11 -> "$leftValue                    $rightValue" //20
                12 -> "$leftValue                   $rightValue" //19
                13 -> "$leftValue                  $rightValue" //18
                14 -> "$leftValue                 $rightValue" //17
                15 -> "$leftValue                $rightValue" //16
                16 -> "$leftValue               $rightValue" //15
                17 -> "$leftValue              $rightValue" //14
                18 -> "$leftValue             $rightValue" //13
                19 -> "$leftValue            $rightValue" //12
                20 -> "$leftValue           $rightValue" //11
                else -> "$leftValue     $rightValue"
            }

            8 -> data = when (right_length) {
                1 -> "$leftValue                             $rightValue" //29
                2 -> "$leftValue                            $rightValue" //28
                3 -> "$leftValue                           $rightValue" //27
                4 -> "$leftValue                          $rightValue" //26
                5 -> "$leftValue                         $rightValue" //25
                6 -> "$leftValue                        $rightValue" //24
                7 -> "$leftValue                       $rightValue" //23
                8 -> "$leftValue                      $rightValue" //22
                9 -> "$leftValue                     $rightValue" //21
                10 -> "$leftValue                    $rightValue" //20
                11 -> "$leftValue                   $rightValue" //19
                12 -> "$leftValue                  $rightValue" //18
                13 -> "$leftValue                 $rightValue" //17
                14 -> "$leftValue                $rightValue" //16
                15 -> "$leftValue               $rightValue" //15
                16 -> "$leftValue              $rightValue" //14
                17 -> "$leftValue             $rightValue" //13
                18 -> "$leftValue            $rightValue" //12
                19 -> "$leftValue           $rightValue" //11
                20 -> "$leftValue          $rightValue" //10
                else -> "$leftValue     $rightValue"
            }

            9 -> data = when (right_length) {
                1 -> "$leftValue                            $rightValue" //28
                2 -> "$leftValue                           $rightValue" //27
                3 -> "$leftValue                          $rightValue" //26
                4 -> "$leftValue                         $rightValue" //25
                5 -> "$leftValue                        $rightValue" //24
                6 -> "$leftValue                       $rightValue" //23
                7 -> "$leftValue                      $rightValue" //22
                8 -> "$leftValue                     $rightValue" //21
                9 -> "$leftValue                    $rightValue" //20
                10 -> "$leftValue                   $rightValue" //19
                11 -> "$leftValue                  $rightValue" //18
                12 -> "$leftValue                 $rightValue" //17
                13 -> "$leftValue                $rightValue" //16
                14 -> "$leftValue               $rightValue" //15
                15 -> "$leftValue              $rightValue" //14
                16 -> "$leftValue             $rightValue" //13
                17 -> "$leftValue            $rightValue" //12
                18 -> "$leftValue           $rightValue" //11
                19 -> "$leftValue          $rightValue" //10
                20 -> "$leftValue         $rightValue" //9
                else -> "$leftValue        $rightValue"
            }

            10 -> data = when (right_length) {
                1 -> "$leftValue                           $rightValue" //27
                2 -> "$leftValue                          $rightValue" //26
                3 -> "$leftValue                         $rightValue" //25
                4 -> "$leftValue                        $rightValue" //24
                5 -> "$leftValue                       $rightValue" //23
                6 -> "$leftValue                      $rightValue" //22
                7 -> "$leftValue                     $rightValue" //21
                8 -> "$leftValue                    $rightValue" //20
                9 -> "$leftValue                   $rightValue" //19
                10 -> "$leftValue                  $rightValue" //18
                11 -> "$leftValue                 $rightValue" //17
                12 -> "$leftValue                $rightValue" //16
                13 -> "$leftValue               $rightValue" //15
                14 -> "$leftValue              $rightValue" //14
                15 -> "$leftValue             $rightValue" //13
                16 -> "$leftValue            $rightValue" //12
                17 -> "$leftValue           $rightValue" //11
                18 -> "$leftValue          $rightValue" //10
                19 -> "$leftValue         $rightValue" //9
                20 -> "$leftValue        $rightValue" //8
                else -> "$leftValue       $rightValue"
            }

            11 -> data = when (right_length) {
                1 -> "$leftValue                          $rightValue" //26
                2 -> "$leftValue                         $rightValue" //25
                3 -> "$leftValue                        $rightValue" //24
                4 -> "$leftValue                       $rightValue" //23
                5 -> "$leftValue                      $rightValue" //22
                6 -> "$leftValue                     $rightValue" //21
                7 -> "$leftValue                    $rightValue" //20
                8 -> "$leftValue                   $rightValue" //19
                9 -> "$leftValue                  $rightValue" //18
                10 -> "$leftValue                 $rightValue" //17
                11 -> "$leftValue                $rightValue" //16
                12 -> "$leftValue               $rightValue" //15
                13 -> "$leftValue              $rightValue" //14
                14 -> "$leftValue             $rightValue" //13
                15 -> "$leftValue            $rightValue" //12
                16 -> "$leftValue           $rightValue" //11
                17 -> "$leftValue          $rightValue" //10
                18 -> "$leftValue         $rightValue" //9
                19 -> "$leftValue        $rightValue" //8
                20 -> "$leftValue       $rightValue" //7
                else -> "$leftValue      $rightValue"
            }

            12 -> data = when (right_length) {
                1 -> "$leftValue                         $rightValue" //25
                2 -> "$leftValue                        $rightValue" //24
                3 -> "$leftValue                       $rightValue" //23
                4 -> "$leftValue                      $rightValue" //22
                5 -> "$leftValue                     $rightValue" //21
                6 -> "$leftValue                    $rightValue" //20
                7 -> "$leftValue                   $rightValue" //19
                8 -> "$leftValue                  $rightValue" //18
                9 -> "$leftValue                 $rightValue" //17
                10 -> "$leftValue                $rightValue" //16
                11 -> "$leftValue               $rightValue" //15
                12 -> "$leftValue              $rightValue" //14
                13 -> "$leftValue             $rightValue" //13
                14 -> "$leftValue            $rightValue" //12
                15 -> "$leftValue           $rightValue" //11
                16 -> "$leftValue          $rightValue" //10
                17 -> "$leftValue         $rightValue" //9
                18 -> "$leftValue        $rightValue" //8
                19 -> "$leftValue       $rightValue" //7
                20 -> "$leftValue      $rightValue" //6
                else -> "$leftValue     $rightValue"
            }

            13 -> data = when (right_length) {
                1 -> "$leftValue                        $rightValue" //24
                2 -> "$leftValue                       $rightValue" //23
                3 -> "$leftValue                      $rightValue" //22
                4 -> "$leftValue                     $rightValue" //21
                5 -> "$leftValue                    $rightValue" //20
                6 -> "$leftValue                   $rightValue" //19
                7 -> "$leftValue                  $rightValue" //18
                8 -> "$leftValue                 $rightValue" //17
                9 -> "$leftValue                $rightValue" //16
                10 -> "$leftValue               $rightValue" //15
                11 -> "$leftValue              $rightValue" //14
                12 -> "$leftValue             $rightValue" //13
                13 -> "$leftValue            $rightValue" //12
                14 -> "$leftValue           $rightValue" //11
                15 -> "$leftValue          $rightValue" //10
                16 -> "$leftValue         $rightValue" //9
                17 -> "$leftValue        $rightValue" //8
                18 -> "$leftValue       $rightValue" //7
                19 -> "$leftValue      $rightValue" //6
                20 -> "$leftValue     $rightValue" //5
                else -> "$leftValue    $rightValue"
            }

            14 -> data = when (right_length) {
                1 -> "$leftValue                       $rightValue" //23
                2 -> "$leftValue                      $rightValue" //22
                3 -> "$leftValue                     $rightValue" //21
                4 -> "$leftValue                    $rightValue" //20
                5 -> "$leftValue                   $rightValue" //19
                6 -> "$leftValue                  $rightValue" //18
                7 -> "$leftValue                 $rightValue" //17
                8 -> "$leftValue                $rightValue" //16
                9 -> "$leftValue               $rightValue" //15
                10 -> "$leftValue              $rightValue" //14
                11 -> "$leftValue             $rightValue" //13
                12 -> "$leftValue            $rightValue" //12
                13 -> "$leftValue           $rightValue" //11
                14 -> "$leftValue          $rightValue" //10
                15 -> "$leftValue         $rightValue" //9
                16 -> "$leftValue        $rightValue" //8
                17 -> "$leftValue       $rightValue" //7
                18 -> "$leftValue      $rightValue" //6
                19 -> "$leftValue     $rightValue" //5
                20 -> "$leftValue    $rightValue" //4
                else -> "$leftValue   $rightValue"
            }

            15 -> data = when (right_length) {
                1 -> "$leftValue                      $rightValue" //22
                2 -> "$leftValue                     $rightValue" //21
                3 -> "$leftValue                    $rightValue" //20
                4 -> "$leftValue                   $rightValue" //19
                5 -> "$leftValue                  $rightValue" //18
                6 -> "$leftValue                 $rightValue" //17
                7 -> "$leftValue                $rightValue" //16
                8 -> "$leftValue               $rightValue" //15
                9 -> "$leftValue              $rightValue" //14
                10 -> "$leftValue             $rightValue" //13
                11 -> "$leftValue            $rightValue" //12
                12 -> "$leftValue           $rightValue" //11
                13 -> "$leftValue          $rightValue" //10
                14 -> "$leftValue         $rightValue" //9
                15 -> "$leftValue        $rightValue" //8
                16 -> "$leftValue       $rightValue" //7
                17 -> "$leftValue      $rightValue" //6
                18 -> "$leftValue     $rightValue" //5
                19 -> "$leftValue    $rightValue" //4
                20 -> "$leftValue   $rightValue" //3
                else -> "$leftValue  $rightValue"
            }

            16 -> data = when (right_length) {
                1 -> "$leftValue                     $rightValue" //21
                2 -> "$leftValue                    $rightValue" //20
                3 -> "$leftValue                   $rightValue" //19
                4 -> "$leftValue                  $rightValue" //18
                5 -> "$leftValue                 $rightValue" //17
                6 -> "$leftValue                $rightValue" //16
                7 -> "$leftValue               $rightValue" //15
                8 -> "$leftValue              $rightValue" //14
                9 -> "$leftValue             $rightValue" //13
                10 -> "$leftValue            $rightValue" //12
                11 -> "$leftValue           $rightValue" //11
                12 -> "$leftValue          $rightValue" //10
                13 -> "$leftValue         $rightValue" //9
                14 -> "$leftValue        $rightValue" //8
                15 -> "$leftValue       $rightValue" //7
                16 -> "$leftValue      $rightValue" //6
                17 -> "$leftValue     $rightValue" //5
                18 -> "$leftValue    $rightValue" //4
                19 -> "$leftValue   $rightValue" //3
                20 -> "$leftValue  $rightValue" //2
                else -> "$leftValue  $rightValue"
            }

            17 -> data = when (right_length) {
                1 -> "$leftValue                    $rightValue" //20
                2 -> "$leftValue                   $rightValue" //19
                3 -> "$leftValue                  $rightValue" //18
                4 -> "$leftValue                 $rightValue" //17
                5 -> "$leftValue                $rightValue" //16
                6 -> "$leftValue               $rightValue" //15
                7 -> "$leftValue              $rightValue" //14
                8 -> "$leftValue             $rightValue" //13
                9 -> "$leftValue            $rightValue" //12
                10 -> "$leftValue           $rightValue" //11
                11 -> "$leftValue          $rightValue" //10
                12 -> "$leftValue         $rightValue" //9
                13 -> "$leftValue        $rightValue" //8
                14 -> "$leftValue       $rightValue" //7
                15 -> "$leftValue      $rightValue" //6
                16 -> "$leftValue     $rightValue" //5
                17 -> "$leftValue    $rightValue" //4
                18 -> "$leftValue   $rightValue" //3
                19 -> "$leftValue  $rightValue" //2
                20 -> "$leftValue $rightValue" //1
                else -> leftValue + "" + rightValue
            }

            18 -> data = when (right_length) {
                1 -> "$leftValue                   $rightValue" //19
                2 -> "$leftValue                  $rightValue" //18
                3 -> "$leftValue                 $rightValue" //17
                4 -> "$leftValue                $rightValue" //16
                5 -> "$leftValue               $rightValue" //15
                6 -> "$leftValue              $rightValue" //14
                7 -> "$leftValue             $rightValue" //13
                8 -> "$leftValue            $rightValue" //12
                9 -> "$leftValue           $rightValue" //11
                10 -> "$leftValue          $rightValue" //10
                11 -> "$leftValue         $rightValue" //9
                12 -> "$leftValue        $rightValue" //8
                13 -> "$leftValue       $rightValue" //7
                14 -> "$leftValue      $rightValue" //6
                15 -> "$leftValue     $rightValue" //5
                16 -> "$leftValue    $rightValue" //4
                17 -> "$leftValue   $rightValue" //3
                18 -> "$leftValue  $rightValue" //2
                19 -> "$leftValue $rightValue" //1
                else -> leftValue + "" + rightValue
            }

            19 -> data = when (right_length) {
                1 -> "$leftValue                  $rightValue" //18
                2 -> "$leftValue                 $rightValue" //17
                3 -> "$leftValue                $rightValue" //16
                4 -> "$leftValue               $rightValue" //15
                5 -> "$leftValue              $rightValue" //14
                6 -> "$leftValue             $rightValue" //13
                7 -> "$leftValue            $rightValue" //12
                8 -> "$leftValue           $rightValue" //11
                9 -> "$leftValue          $rightValue" //10
                10 -> "$leftValue         $rightValue" //9
                11 -> "$leftValue        $rightValue" //8
                12 -> "$leftValue       $rightValue" //7
                13 -> "$leftValue      $rightValue" //6
                14 -> "$leftValue     $rightValue" //5
                15 -> "$leftValue    $rightValue" //4
                16 -> "$leftValue   $rightValue" //3
                17 -> "$leftValue  $rightValue" //2
                18 -> "$leftValue $rightValue" //1
                else -> leftValue + "" + rightValue
            }

            20 -> data = when (right_length) {
                1 -> "$leftValue                 $rightValue" //17
                2 -> "$leftValue                $rightValue" //16
                3 -> "$leftValue               $rightValue" //15
                4 -> "$leftValue              $rightValue" //14
                5 -> "$leftValue             $rightValue" //13
                6 -> "$leftValue            $rightValue" //12
                7 -> "$leftValue           $rightValue" //11
                8 -> "$leftValue          $rightValue" //10
                9 -> "$leftValue         $rightValue" //9
                10 -> "$leftValue        $rightValue" //8
                11 -> "$leftValue       $rightValue" //7
                12 -> "$leftValue      $rightValue" //6
                13 -> "$leftValue     $rightValue" //5
                14 -> "$leftValue    $rightValue" //4
                15 -> "$leftValue   $rightValue" //3
                16 -> "$leftValue  $rightValue" //2
                17 -> "$leftValue $rightValue" //1
                else -> leftValue + "" + rightValue
            }

            else -> data = "$leftValue     $rightValue"
        }
        return data ?: "$leftValue     $rightValue"
    }

    fun alignRightSize6(data: String): String {
        val maxPadding = 13
        val padding = maxOf(0, maxPadding - data.length)
        return " ".repeat(padding) + data
    }

    fun alignRightSize7(data: String): String {
        val maxPadding = 11
        val padding = maxOf(0, maxPadding - data.length)
        return " ".repeat(padding) + data
    }

    fun alignRightSize5(data: String): String {
        val maxPadding = 14
        val padding = maxOf(0, maxPadding - data.length)
        return " ".repeat(padding) + data
    }

    fun leftRightAlignmentSize2(leftValue: String, rightValue: String): String? {
        if (leftValue.length != 10) {
            return null
        }

        // Calculate padding needed between left and right values
        // The original implementation uses 28 spaces for 1-character right value
        val basePadding = 18  // This is the minimum padding needed for the longest right value
        val padding = maxOf(0, basePadding - rightValue.length + 10)

        return "$leftValue${" ".repeat(padding)}$rightValue"
    }
}