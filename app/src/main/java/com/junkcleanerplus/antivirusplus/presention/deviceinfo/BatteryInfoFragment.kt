package com.junkcleanerplus.antivirusplus.presention.deviceinfo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.junkcleanerplus.antivirusplus.databinding.FragmentBatteryInfoBinding

class BatteryInfoFragment : Fragment() {

    private var _binding: FragmentBatteryInfoBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBatteryInfoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupBackButton()
        displayBatteryInfo()
    }

    private fun setupBackButton() {
        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun displayBatteryInfo() {
        val context = requireContext()

        // Battery Status Section
        binding.tvBatteryLevelValue.text = BatteryInfoHelper.getBatteryLevel(context)
        binding.tvBatteryHealthValue.text = BatteryInfoHelper.getBatteryHealth(context)
        binding.tvChargingStatusValue.text = BatteryInfoHelper.getChargingStatus(context)
        binding.tvBatteryPresentValue.text = BatteryInfoHelper.getBatteryPresent(context)

        // Battery Details Section
        binding.tvBatteryVoltageValue.text = BatteryInfoHelper.getBatteryVoltage(context)
        binding.tvBatteryTechnologyValue.text = BatteryInfoHelper.getBatteryTechnology(context)
        binding.tvBatteryTempValue.text = BatteryInfoHelper.getBatteryTemperature(context)
        binding.tvBatteryScaleValue.text = BatteryInfoHelper.getBatteryScale(context)

        // Charging Information Section
        binding.tvPowerSourceValue.text = BatteryInfoHelper.getPowerSource(context)
        binding.tvPluggedStatusValue.text = BatteryInfoHelper.getPluggedStatus(context)
        binding.tvChargingTimeValue.text = BatteryInfoHelper.getChargingTimeEstimate(context)

        // Additional Metrics Section
        binding.tvCurrentAverageValue.text = BatteryInfoHelper.getCurrentAverage(context)
        binding.tvCurrentNowValue.text = BatteryInfoHelper.getCurrentNow(context)
        binding.tvEnergyCounterValue.text = BatteryInfoHelper.getEnergyCounter(context)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
